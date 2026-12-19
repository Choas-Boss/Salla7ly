public interface ITechnicianService
{
    Task<TechnicianProfileDto> GetMyProfileAsync(CancellationToken ct);
    Task<TechnicianProfileDto> GetProfileAsync(long technicianId, CancellationToken ct); // للـ Admin
    Task<TechnicianProfileDto> UpdateMyProfileAsync(UpdateTechnicianProfileDto dto, CancellationToken ct);
    Task<TechnicianProfileDto> UpdateCoverageAsync(UpdateCoverageDto dto, CancellationToken ct);
}
