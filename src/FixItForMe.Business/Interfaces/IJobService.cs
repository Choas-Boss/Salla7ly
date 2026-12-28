using FixItForMe.Contracts.Jobs;

public interface IJobService
{
    Task<JobDto> GetAsync(long requestId, long userId);
    Task<JobDto> StartAsync(long requestId, long userId);
    Task<JobDto> CompleteAsync(long requestId, long userId);
    Task<JobDto> ConfirmCompleteAsync(long requestId, long clientId);

    Task<IReadOnlyList<TechnicianJobSummaryDto>> GetForTechnicianAsync(long technicianId);

    Task<AssignedJobAddressDto> GetAssignedJobAddressAsync(
        long requestId,
        long technicianId
    );
}