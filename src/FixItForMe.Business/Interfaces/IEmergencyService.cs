using FixItForMe.Contracts.Emergency;

public interface IEmergencyService
{
    Task<IReadOnlyList<EmergencyServiceDto>> GetEmergencyServicesAsync();
}