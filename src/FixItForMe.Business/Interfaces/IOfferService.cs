using FixItForMe.Contracts.Offers;

namespace FixItForMe.Business.Interfaces;

public interface IOfferService
{
    Task<OfferDto> CreateAsync(CreateOfferDto dto, CancellationToken ct = default);
    Task WithdrawAsync(long offerId, CancellationToken ct = default);

    // sortBy: "price" | "time" | "rating"
    Task<IReadOnlyList<OfferDto>> GetForRequestAsync(long requestId, string sortBy = "price", CancellationToken ct = default);

    Task AcceptAsync(long offerId, CancellationToken ct = default);
}