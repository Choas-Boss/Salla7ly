namespace FixItForMe.Contracts.Catalog;

public record CategoryDto(
    int Id,
    string Name,
    string? IconUrl
);

public record ServiceDto(
    int Id,
    int CategoryId,
    string Name,
    string? Description,
    decimal? StartingPrice
);
