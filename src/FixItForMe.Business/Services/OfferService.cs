using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Interfaces;
using FixItForMe.Business.Mappings;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.Contracts.Offers;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using FluentValidation;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Business.Services;

public class OfferService(
    AppDbContext db,
    ICurrentUser currentUser,
    IValidator<CreateOfferDto> validator,
    INotificationService notifications) : IOfferService
{
    public async Task<OfferDto> CreateAsync(
        CreateOfferDto dto, CancellationToken ct = default)
    {
        await validator.ValidateAndThrowAsync(dto, ct);

        long techId = currentUser.UserId
            ?? throw new ForbiddenException("Login required.");

        var request = await db.RepairRequests
            .FirstOrDefaultAsync(r => r.Id == dto.RequestId, ct)
            ?? throw new NotFoundException("Request not found.");

        if (request.Status != RequestStatus.Pending)
            throw new BusinessRuleException("Request is not open.");

        if (request.ClientId == techId)
            throw new BusinessRuleException("You cannot offer on your own request.");

        // Technician must be verified and match the request category and city
        var tech = await db.Set<TechnicianProfile>()
            .AsNoTracking()
            .Where(t => t.UserId == techId)
            .Select(t => new
            {
                t.VerificationStatus,
                HasCategory = t.Categories.Any(c => c.CategoryId == request.CategoryId),
                HasCity = t.Cities.Any(c => c.CityId == request.CityId)
            })
            .FirstOrDefaultAsync(ct)
            ?? throw new BusinessRuleException("Technician profile not found.");

        if (tech.VerificationStatus != VerificationStatus.Verified)
            throw new BusinessRuleException("Your account is not verified yet.");

        if (!tech.HasCategory)
            throw new BusinessRuleException("This request is outside your specialties.");

        if (!tech.HasCity)
            throw new BusinessRuleException("This request is outside your coverage cities.");

        if (await db.Offers.AnyAsync(
            o => o.RequestId == dto.RequestId && o.TechnicianId == techId
                 && o.Status != OfferStatus.Withdrawn, ct))
            throw new BusinessRuleException("You already made an offer on this request.");

        var offer = new Offer
        {
            RequestId = dto.RequestId,
            TechnicianId = techId,
            Price = dto.Price,
            EstimatedHours = dto.EstimatedHours,
            Note = dto.Note
        };

        db.Offers.Add(offer);
        await db.SaveChangesAsync(ct);

        var name = await db.Users
            .Where(u => u.Id == techId)
            .Select(u => u.FullName)
            .FirstAsync(ct);

        await notifications.CreateAsync(
            userId: request.ClientId,
            title: "عرض جديد",
            message: $"وصلك عرض جديد من {name} على طلبك.",
            requestId: request.Id,
            ct: ct);

        return offer.ToDto(name);
    }

    public async Task WithdrawAsync(
        long offerId, CancellationToken ct = default)
    {
        var offer = await db.Offers
            .FirstOrDefaultAsync(o => o.Id == offerId, ct)
            ?? throw new NotFoundException("Offer not found.");

        if (offer.TechnicianId != currentUser.UserId)
            throw new ForbiddenException("This is not your offer.");

        if (offer.Status != OfferStatus.Pending)
            throw new BusinessRuleException("Only pending offers can be withdrawn.");

        offer.Status = OfferStatus.Withdrawn;
        await db.SaveChangesAsync(ct);
    }

    public async Task<IReadOnlyList<OfferDto>> GetForRequestAsync(
        long requestId,
        string sortBy = "price",
        CancellationToken ct = default)
    {
        var request = await db.RepairRequests
            .FirstOrDefaultAsync(r => r.Id == requestId, ct)
            ?? throw new NotFoundException("Request not found.");

        if (request.ClientId != currentUser.UserId)
            throw new ForbiddenException("This is not your request.");

        var query = db.Offers
            .Where(o => o.RequestId == requestId &&
                        o.Status != OfferStatus.Withdrawn);

        query = sortBy.ToLower() switch
        {
            "time" => query.OrderBy(o => o.EstimatedHours),

            "rating" => query.OrderByDescending(o =>
                db.Reviews
                    .Where(r => r.TechnicianId == o.TechnicianId)
                    .Average(r => (double?)r.Rating) ?? 0),

            _ => query.OrderBy(o => o.Price)
        };

        var offers = await query
            .Select(o => new
            {
                Offer = o,
                TechnicianName = o.Technician.FullName,
                AverageRating = db.Reviews
                    .Where(r => r.TechnicianId == o.TechnicianId)
                    .Average(r => (double?)r.Rating) ?? 0
            })
            .ToListAsync(ct);

        return offers
            .Select(x => x.Offer.ToDto(
                x.TechnicianName,
                x.AverageRating))
            .ToList();
    }

    public async Task AcceptAsync(
        long offerId, CancellationToken ct = default)
    {
        long acceptedTechnicianId;
        long requestId;
        List<long> rejectedTechnicianIds;

        await using var transaction =
            await db.Database.BeginTransactionAsync(ct);

        try
        {
            var offer = await db.Offers
                .Include(o => o.Request)
                .FirstOrDefaultAsync(o => o.Id == offerId, ct)
                ?? throw new NotFoundException("Offer not found.");

            if (offer.Request.ClientId != currentUser.UserId)
                throw new ForbiddenException("This is not your request.");

            if (offer.Request.Status != RequestStatus.Pending)
                throw new ConflictException(
                    "Request already has an accepted offer.");

            if (offer.Status != OfferStatus.Pending)
                throw new BusinessRuleException(
                    "Offer is no longer available.");

            offer.Status = OfferStatus.Accepted;
            offer.Request.Status = RequestStatus.Accepted;
            offer.Request.AssignedTechnicianId = offer.TechnicianId;

            var others = await db.Offers
                .Where(o => o.RequestId == offer.RequestId &&
                            o.Id != offerId &&
                            o.Status == OfferStatus.Pending)
                .ToListAsync(ct);

            foreach (var other in others)
                other.Status = OfferStatus.Rejected;

            acceptedTechnicianId = offer.TechnicianId;
            requestId = offer.RequestId;
            rejectedTechnicianIds = others
                .Select(o => o.TechnicianId)
                .ToList();

            await db.SaveChangesAsync(ct);
            await transaction.CommitAsync(ct);
        }
        catch (DbUpdateConcurrencyException)
        {
            await transaction.RollbackAsync(ct);

            throw new ConflictException(
                "Someone changed this request. Refresh and try again.");
        }
        catch
        {
            await transaction.RollbackAsync(ct);
            throw;
        }

        // Notifications are sent only after the transaction succeeds.
        await notifications.CreateAsync(
            userId: acceptedTechnicianId,
            title: "تم قبول عرضك",
            message: $"تم قبول عرضك على الطلب رقم {requestId}.",
            requestId: requestId,
            ct: ct);

        foreach (var technicianId in rejectedTechnicianIds)
        {
            await notifications.CreateAsync(
                userId: technicianId,
                title: "تم إغلاق عرضك",
                message: $"تم قبول عرض فني آخر على الطلب رقم {requestId}.",
                requestId: requestId,
                ct: ct);
        }
    }
}