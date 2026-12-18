using FixItForMe.Contracts.Emergency;

namespace FixItForMe.Business.Services.Emergency;

public interface IEmergencyService
{
    Task<IReadOnlyList<EmergencyServiceDto>> GetEmergencyServicesAsync();
}