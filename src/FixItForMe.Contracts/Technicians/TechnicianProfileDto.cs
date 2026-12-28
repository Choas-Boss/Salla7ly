
using FixItForMe.Contracts.Enums;

public record TechnicianProfileDto(
    long UserId,
    string FullName,
    string? Bio,
    short? YearsExperience,
    VerificationStatus VerificationStatus,
    string? StatusReason,
    bool AcceptsEmergencies,
    IReadOnlyList<long> CategoryIds,
    IReadOnlyList<long> CityIds,
    double? CoverageLatitude,
    double? CoverageLongitude,
    int? CoverageRadiusKm
);
