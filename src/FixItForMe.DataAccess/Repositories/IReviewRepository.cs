using FixItForMe.DataAccess.Entities;

namespace FixItForMe.DataAccess.Repositories;

public interface IReviewRepository
{
    Task<RepairRequest?> GetCompletedRequestAsync(
        long requestId,
        long clientId,
        CancellationToken ct = default);

    Task AddAsync(
        Review review,
        CancellationToken ct = default);

    Task<bool> ExistsForRequestAsync(
        long requestId,
        CancellationToken ct = default);

    Task<(IReadOnlyList<Review> Items, int Total)> GetTechnicianReviewsAsync(
        long technicianId,
        int page,
        int pageSize,
        CancellationToken ct = default);
}