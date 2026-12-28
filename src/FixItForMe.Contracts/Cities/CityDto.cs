
namespace Contracts.Cities;

public sealed record CityDto(
    long Id,
    string NameEn,
    string NameAr,
    double? Latitude,
    double? Longitude
);
