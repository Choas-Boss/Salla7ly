namespace FixItForMe.Contracts.Offers;

// TechnicianId is NOT here: the controller takes it from ICurrentUser.
public record CreateOfferDto(
    long RequestId,
    decimal Price,
    int EstimatedHours,
    string? Note);
