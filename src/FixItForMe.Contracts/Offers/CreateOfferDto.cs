namespace FixItForMe.Contracts.Offers;

// TechnicianId is NOT here: the service takes it from ICurrentUser.
public record CreateOfferDto(
    long RequestId,
    decimal Price,
    int EstimatedHours,
    string? Note);