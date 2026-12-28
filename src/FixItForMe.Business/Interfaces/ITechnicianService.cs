
using FixItForMe.Contracts.Technicians;

namespace FixItForMe.Business.Interfaces;

public interface ITechnicianService
{
    Task<TechnicianProfileDto> GetMyProfileAsync(
        CancellationToken ct);

    Task<TechnicianProfileDto> GetProfileAsync(
        long id,
        CancellationToken ct);

    Task<TechnicianProfileDto> UpdateMyProfileAsync(
        UpdateTechnicianProfileDto dto,
        CancellationToken ct);

    Task<TechnicianProfileDto> UpdateCoverageAsync(
        UpdateCoverageDto dto,
        CancellationToken ct = default);
}
