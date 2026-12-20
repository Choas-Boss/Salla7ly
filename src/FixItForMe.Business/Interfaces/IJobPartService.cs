using FixItForMe.Contracts.Jobs;

public interface IJobPartService
{
    Task<IReadOnlyList<JobPartDto>> ListAsync(long requestId, long userId);
    Task<JobPartDto> ProposeAsync(long requestId, long userId, ProposePartRequest request);
    Task<JobPartDto> DecideAsync(long requestId, long partId, long userId, DecidePartRequest request);
    Task<JobCostSummaryDto> GetCostSummaryAsync(long requestId, long userId);
}