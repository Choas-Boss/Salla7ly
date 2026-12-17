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
        await _db.SaveChangesAsync();
    }
}