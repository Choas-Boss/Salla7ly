using FixItForMe.Contracts.Enums;

namespace FixItForMe.Contracts.Offers;

public record OfferDto(
    long Id,
    long RequestId,
    long TechnicianId,
    string TechnicianName,
    double AverageRating,
    decimal Price,
    int EstimatedHours,
    string? Note,
    OfferStatus Status,
    DateTimeOffset CreatedAt);
