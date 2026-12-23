using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Reviews;

namespace FixItForMe.Business.Interfaces;

public interface IReviewService
{
    Task<ReviewDto> CreateAsync(
        CreateReviewRequest request,
        CancellationToken ct = default);

    Task<PagedResult<ReviewDto>> GetTechnicianReviewsAsync(
        long technicianId,
        int page,
        int pageSize,
        CancellationToken ct = default);
}