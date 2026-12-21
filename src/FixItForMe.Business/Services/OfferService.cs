using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.Contracts.Offers;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using FluentValidation;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Business.Services;

public class OfferService(AppDbContext db, ICurrentUser currentUser,
    IValidator<CreateOfferDto> validator) : IOfferService
{
    public async Task<OfferDto> CreateAsync(CreateOfferDto dto, CancellationToken ct = default)
    {
        await validator.ValidateAndThrowAsync(dto, ct);
        long techId = currentUser.UserId
    ?? throw new ForbiddenException("Login required.");

        var request = await db.RepairRequests.FirstOrDefaultAsync(r => r.Id == dto.RequestId, ct)
            ?? throw new NotFoundException("Request not found.");

        if (request.Status != RequestStatus.Pending)
            throw new BusinessRuleException("Request is not open.");
        if (request.ClientId == techId)
            throw new BusinessRuleException("You cannot offer on your own request.");
        if (await db.Offers.AnyAsync(o => o.RequestId == dto.RequestId && o.TechnicianId == techId, ct))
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

        var name = await db.Users.Where(u => u.Id == techId).Select(u => u.FullName).FirstAsync(ct);

        return new OfferDto(offer.Id, offer.RequestId, techId, name, 0,
            offer.Price, offer.EstimatedHours, offer.Note,
            offer.Status.ToString(), offer.CreatedAt);
    }

    public async Task WithdrawAsync(long offerId, CancellationToken ct = default)
    {
        var offer = await db.Offers.FirstOrDefaultAsync(o => o.Id == offerId, ct)
            ?? throw new NotFoundException("Offer not found.");

        if (offer.TechnicianId != currentUser.UserId)
            throw new ForbiddenException("This is not your offer.");
        if (offer.Status != OfferStatus.Pending)
            throw new BusinessRuleException("Only pending offers can be withdrawn.");

        offer.Status = OfferStatus.Withdrawn;
        await db.SaveChangesAsync(ct);
    }

    public async Task<IReadOnlyList<OfferDto>> GetForRequestAsync(long requestId, string sortBy = "price", CancellationToken ct = default)
    {
        var request = await db.RepairRequests.FirstOrDefaultAsync(r => r.Id == requestId, ct)
            ?? throw new NotFoundException("Request not found.");

        if (request.ClientId != currentUser.UserId)
            throw new ForbiddenException("This is not your request.");

        var query = db.Offers.Where(o => o.RequestId == requestId && o.Status != OfferStatus.Withdrawn);

        query = sortBy == "time"
            ? query.OrderBy(o => o.EstimatedHours)
            : query.OrderBy(o => o.Price);

        return await query
            .Select(o => new OfferDto(o.Id, o.RequestId, o.TechnicianId, o.Technician.FullName, 0,
                o.Price, o.EstimatedHours, o.Note, o.Status.ToString(), o.CreatedAt))
            .ToListAsync(ct);
    }
    public async Task AcceptAsync(long offerId, CancellationToken ct = default)
    {
        var offer = await db.Offers.Include(o => o.Request)
            .FirstOrDefaultAsync(o => o.Id == offerId, ct)
            ?? throw new NotFoundException("Offer not found.");

        if (offer.Request.ClientId != currentUser.UserId)
            throw new ForbiddenException("This is not your request.");
        if (offer.Request.Status != RequestStatus.Pending)
            throw new ConflictException("Request already has an accepted offer.");
        if (offer.Status != OfferStatus.Pending)
            throw new BusinessRuleException("Offer is no longer available.");

        offer.Status = OfferStatus.Accepted;
        offer.Request.Status = RequestStatus.Accepted;

        var others = await db.Offers
            .Where(o => o.RequestId == offer.RequestId && o.Id != offerId && o.Status == OfferStatus.Pending)
            .ToListAsync(ct);
        foreach (var other in others)
            other.Status = OfferStatus.Rejected;

        try
        {
            // One SaveChanges = one transaction: all or nothing
            await db.SaveChangesAsync(ct);
        }
        catch (DbUpdateConcurrencyException)
        {
            throw new ConflictException("Someone changed this request. Refresh and try again.");
        }
    }
}