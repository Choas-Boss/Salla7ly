using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Interfaces;
using FixItForMe.Business.Mapping;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.Contracts.Offers;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Business.Services;

public class OfferService(AppDbContext context, INotificationService notifications) : IOfferService
{
    public async Task<OfferDto> CreateAsync(CreateOfferDto dto, long technicianId, CancellationToken ct = default)
    {
        var request = await context.RepairRequests
            .AsNoTracking()
            .FirstOrDefaultAsync(r => r.Id == dto.RequestId, ct)
            ?? throw new NotFoundException("Request not found.");

        if (request.Status != RequestStatus.Pending)
            throw new BusinessRuleException("This request is not open for offers.");

        // Offers has a unique index on (RequestId, TechnicianId) filtered to Status <> 'Withdrawn',
        // so a technician may offer again after withdrawing, but only one live offer at a time.
        var hasLiveOffer = await context.Offers
            .AnyAsync(o => o.RequestId == dto.RequestId
                        && o.TechnicianId == technicianId
                        && o.Status != OfferStatus.Withdrawn, ct);

        if (hasLiveOffer)
            throw new BusinessRuleException("You already have an offer on this request.");

        var offer = new Offer
        {
            RequestId = dto.RequestId,
            TechnicianId = technicianId,
            Price = dto.Price,
            EstimatedHours = dto.EstimatedHours,
            Note = dto.Note?.Trim(),
            Status = OfferStatus.Pending
        };

        context.Offers.Add(offer);
        await context.SaveChangesAsync(ct);

        var technicianName = await TechnicianNameAsync(technicianId, ct);

        await notifications.CreateAsync(
            userId: request.ClientId,
            title: "عرض جديد",
            message: $"وصلك عرض جديد من {technicianName} على طلبك.",
            requestId: request.Id,
            ct: ct);

        var ratings = await AverageRatingsAsync([technicianId], ct);

        return offer.ToDto(technicianName, ratings.GetValueOrDefault(technicianId));
    }

    public async Task WithdrawAsync(long offerId, long technicianId, CancellationToken ct = default)
    {
        var offer = await context.Offers
            .FirstOrDefaultAsync(o => o.Id == offerId, ct)
            ?? throw new NotFoundException("Offer not found.");

        // Someone else's offer is reported as missing, the same way JobService hides other people's jobs.
        if (offer.TechnicianId != technicianId)
            throw new NotFoundException("Offer not found.");

        if (offer.Status != OfferStatus.Pending)
            throw new BusinessRuleException("Only a pending offer can be withdrawn.");

        offer.Status = OfferStatus.Withdrawn;
        await context.SaveChangesAsync(ct);
    }

    public async Task<IReadOnlyList<OfferDto>> GetForRequestAsync(
        long requestId, long clientId, string sortBy = "price", CancellationToken ct = default)
    {
        var request = await context.RepairRequests
            .AsNoTracking()
            .FirstOrDefaultAsync(r => r.Id == requestId, ct)
            ?? throw new NotFoundException("Request not found.");

        if (request.ClientId != clientId)
            throw new NotFoundException("Request not found.");

        var rows = await context.Offers
            .AsNoTracking()
            .Where(o => o.RequestId == requestId && o.Status != OfferStatus.Withdrawn)
            .Select(o => new { Offer = o, TechnicianName = o.Technician.FullName })
            .ToListAsync(ct);

        var ratings = await AverageRatingsAsync(
            rows.Select(r => r.Offer.TechnicianId).Distinct().ToList(), ct);

        var offers = rows
            .Select(r => r.Offer.ToDto(r.TechnicianName, ratings.GetValueOrDefault(r.Offer.TechnicianId)))
            .ToList();

        // A wrong sort key is a client bug, not a reason to quietly return price order.
        return (sortBy ?? "price").Trim().ToLowerInvariant() switch
        {
            "price" => offers.OrderBy(o => o.Price).ThenBy(o => o.EstimatedHours).ToList(),
            "time" => offers.OrderBy(o => o.EstimatedHours).ThenBy(o => o.Price).ToList(),
            "rating" => offers.OrderByDescending(o => o.AverageRating).ThenBy(o => o.Price).ToList(),
            _ => throw new BusinessRuleException("Unknown sort. Use price, time or rating.")
        };
    }

    public async Task AcceptAsync(long offerId, long clientId, CancellationToken ct = default)
    {
        var offer = await context.Offers
            .Include(o => o.Request)
            .FirstOrDefaultAsync(o => o.Id == offerId, ct)
            ?? throw new NotFoundException("Offer not found.");

        var request = offer.Request;

        if (request.ClientId != clientId)
            throw new NotFoundException("Offer not found.");

        // The request is the guard against a second winner, so it is checked before the offer itself.
        if (request.Status != RequestStatus.Pending)
            throw new ConflictException("This request already has an accepted offer.");

        if (offer.Status != OfferStatus.Pending)
            throw new BusinessRuleException("This offer is no longer available.");

        var now = DateTimeOffset.UtcNow;
        var fromStatus = request.Status;

        offer.Status = OfferStatus.Accepted;

        request.Status = RequestStatus.Accepted;
        request.AssignedTechnicianId = offer.TechnicianId;
        request.UpdatedAt = now;
        request.StatusHistory.Add(new RequestStatusHistory
        {
            FromStatus = fromStatus,
            ToStatus = RequestStatus.Accepted,
            ChangedByUserId = clientId,
            ChangedAt = now
        });

        var rejected = await context.Offers
            .Where(o => o.RequestId == request.Id && o.Id != offer.Id && o.Status == OfferStatus.Pending)
            .ToListAsync(ct);

        foreach (var other in rejected)
            other.Status = OfferStatus.Rejected;

        try
        {
            // One SaveChanges = one transaction: the accepted offer, the request row, its history row and
            // every rejected offer commit together. RowVersion on RepairRequest turns a concurrent second
            // accept into DbUpdateConcurrencyException instead of a silent second winner.
            await context.SaveChangesAsync(ct);
        }
        catch (DbUpdateConcurrencyException)
        {
            throw new ConflictException("This request was changed by someone else. Refresh and try again.");
        }

        // Notifications go out after the accept is committed, so a notification failure never undoes it.
        await notifications.CreateAsync(
            userId: offer.TechnicianId,
            title: "تم قبول عرضك",
            message: $"تم قبول عرضك على الطلب رقم {offer.RequestId}.",
            requestId: offer.RequestId,
            ct: ct);

        foreach (var other in rejected)
        {
            await notifications.CreateAsync(
                userId: other.TechnicianId,
                title: "تم إغلاق عرضك",
                message: $"تم قبول عرض فني آخر على الطلب رقم {offer.RequestId}.",
                requestId: offer.RequestId,
                ct: ct);
        }
    }

    public async Task<IReadOnlyList<OfferDto>> GetForTechnicianAsync(
        long technicianId, CancellationToken ct = default)
    {
        var rows = await context.Offers
            .AsNoTracking()
            .Where(o => o.TechnicianId == technicianId && o.Status != OfferStatus.Withdrawn)
            .OrderByDescending(o => o.Id)
            .Select(o => new { Offer = o, TechnicianName = o.Technician.FullName })
            .ToListAsync(ct);

        var ratings = await AverageRatingsAsync([technicianId], ct);
        var rating = ratings.GetValueOrDefault(technicianId);

        return rows
            .Select(r => r.Offer.ToDto(r.TechnicianName, rating))
            .ToList();
    }
    private Task<string> TechnicianNameAsync(long technicianId, CancellationToken ct) =>
        context.Users
            .AsNoTracking()
            .Where(u => u.Id == technicianId)
            .Select(u => u.FullName)
            .FirstAsync(ct);

    private async Task<Dictionary<long, double>> AverageRatingsAsync(
        IReadOnlyCollection<long> technicianIds, CancellationToken ct)
    {
        if (technicianIds.Count == 0)
            return [];

        return await context.Reviews
            .AsNoTracking()
            .Where(r => technicianIds.Contains(r.TechnicianId) && !r.IsHidden)
            .GroupBy(r => r.TechnicianId)
            .Select(g => new { TechnicianId = g.Key, Average = g.Average(r => r.Rating) })
            .ToDictionaryAsync(x => x.TechnicianId, x => Math.Round(x.Average, 2), ct);
    }
}
