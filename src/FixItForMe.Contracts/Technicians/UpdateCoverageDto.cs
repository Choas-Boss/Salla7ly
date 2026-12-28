
namespace FixItForMe.Contracts.Technicians;

public record UpdateCoverageDto(
    IReadOnlyList<long> CategoryIds,
    IReadOnlyList<long> CityIds,
    double? CoverageLatitude = null,
    double? CoverageLongitude = null,
    int? CoverageRadiusKm = null
);
