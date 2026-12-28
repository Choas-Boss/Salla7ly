using FixItForMe.Contracts.Offers;

namespace FixItForMe.Business.Interfaces;

public interface IOfferService
{
    Task<OfferDto> CreateAsync(CreateOfferDto dto, long technicianId, CancellationToken ct = default);

    Task WithdrawAsync(long offerId, long technicianId, CancellationToken ct = default);

    Task AcceptAsync(long offerId, long clientId, CancellationToken ct = default);

    // sortBy: "price" | "time" | "rating"
    Task<IReadOnlyList<OfferDto>> GetForRequestAsync(
        long requestId, long clientId, string sortBy = "price", CancellationToken ct = default);

    Task<IReadOnlyList<OfferDto>> GetForTechnicianAsync(
        long technicianId, CancellationToken ct = default);
}
