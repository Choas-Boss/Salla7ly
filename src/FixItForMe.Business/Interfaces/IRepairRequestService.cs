using Contracts.Requests;

namespace FixItForMe.Business.Interfaces;

public interface IRepairRequestService
{
    Task<RepairRequestDetailsDto> CreateAsync(
        CreateRepairRequestDto dto,
        CancellationToken ct = default);
}