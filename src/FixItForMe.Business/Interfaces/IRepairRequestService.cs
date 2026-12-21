using Contracts.Requests;
using FixItForMe.Contracts.Common;

namespace FixItForMe.Business.Interfaces;

public interface IRepairRequestService
{
    Task<RepairRequestDetailsDto> CreateAsync(
        CreateRepairRequestDto dto,
        CancellationToken ct = default);

    Task<PagedResult<RepairRequestSummaryDto>> GetMineAsync(
        int page,
        int pageSize,
        CancellationToken ct = default);

    Task<RepairRequestDetailsDto> GetDetailsAsync(
        long id,
        CancellationToken ct = default);

    Task CancelAsync(
    long id,
    CancelRequestDto dto,
    CancellationToken ct = default);

    Task<PagedResult<OpenRequestFeedItemDto>> GetOpenFeedAsync(
    OpenFeedFilterDto filter,
    CancellationToken ct = default);
}