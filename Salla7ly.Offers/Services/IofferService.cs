using Salla7ly.Offers.Models;

namespace Salla7ly.Offers.Services;

public interface IOfferService
{
    Task<Offer> CreateOfferAsync(long requestId, long technicianId,
        decimal basePrice, DateTimeOffset promisedArrivalAt, string? note);

    Task WithdrawOfferAsync(long offerId, long technicianId);
}