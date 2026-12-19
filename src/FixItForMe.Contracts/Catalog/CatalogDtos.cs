namespace FixItForMe.Contracts.Catalog;

public record CategoryDto(
    long Id,
    string Slug,
    string NameEn,
    string NameAr,
    bool RequiresLicense
);

public record ServiceDto(
    int Id,
    long CategoryId,
    string Name,
    string? Description,
    decimal? StartingPrice
);