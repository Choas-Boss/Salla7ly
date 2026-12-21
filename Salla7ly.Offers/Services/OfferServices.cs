using Microsoft.EntityFrameworkCore;
using Salla7ly.Offers.Data;
using Salla7ly.Offers.Models;

namespace Salla7ly.Offers.Services;

public class OfferService : IOfferService
{
    private readonly OfferDbContext _db;

    public OfferService(OfferDbContext db)
    {
        _db = db;
    }

    public async Task<Offer> CreateOfferAsync(long requestId, long technicianId,
        decimal basePrice, DateTimeOffset promisedArrivalAt, string? note)
    {
        if (basePrice <= 0)
            throw new ArgumentException("السعر لازم يكون أكبر من صفر");

        bool alreadyOffered = await _db.Offers.AnyAsync(o =>
            o.RequestId == requestId && o.TechnicianId == technicianId);

        if (alreadyOffered)
            throw new InvalidOperationException("قدّمت عرض على الطلب ده قبل كده");

        var offer = new Offer
        {
            RequestId = requestId,
            TechnicianId = technicianId,
            BasePrice = basePrice,
            PromisedArrivalAt = promisedArrivalAt,
            Note = note,
            Status = "pending"
        };

        _db.Offers.Add(offer);
        await _db.SaveChangesAsync();

        return offer;
    }

    public async Task WithdrawOfferAsync(long offerId, long technicianId)
    {
        var offer = await _db.Offers.FindAsync(offerId);

        if (offer is null)
            throw new KeyNotFoundException("العرض مش موجود");

        if (offer.TechnicianId != technicianId)
            throw new UnauthorizedAccessException("مش ليك تسحب العرض ده");

        if (offer.Status != "pending")
            throw new InvalidOperationException("مينفعش تسحب عرض اتقبل أو اتقفل");

        offer.Status = "withdrawn";
        offer.WithdrawnAt = DateTimeOffset.Now;
        offer.UpdatedAt = DateTimeOffset.Now;
        await _db.SaveChangesAsync();
    }

    public async Task<List<Offer>> GetOffersForRequestAsync(long requestId, string sortBy)
    {
        var query = _db.Offers.Where(o => o.RequestId == requestId);

        query = sortBy switch
        {
            "time" => query.OrderBy(o => o.PromisedArrivalAt),
            _ => query.OrderBy(o => o.BasePrice)
        };

        return await query.ToListAsync();
    }

    public async Task AcceptOfferAsync(long offerId, long clientId)
    {
        var offer = await _db.Offers.FindAsync(offerId);

        if (offer is null)
            throw new KeyNotFoundException("العرض مش موجود");

        if (offer.Status != "pending")
            throw new InvalidOperationException("العرض ده اتقبل أو اتقفل قبل كده");

        var otherOffers = await _db.Offers
            .Where(o => o.RequestId == offer.RequestId && o.Id != offer.Id)
            .ToListAsync();

        offer.Status = "accepted";
        offer.AcceptedAt = DateTimeOffset.Now;
        offer.UpdatedAt = DateTimeOffset.Now;

        foreach (var other in otherOffers)
        {
            other.Status = "closed";
            other.UpdatedAt = DateTimeOffset.Now;
        }

        _db.Notifications.Add(new Notification
        {
            UserId = offer.TechnicianId,
            Type = "offer_accepted",
            RequestId = offer.RequestId,
            OfferId = offer.Id,
            Title = "تم قبول عرضك",
            Body = null
        });

        await _db.SaveChangesAsync();
    }
}