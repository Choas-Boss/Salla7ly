using FixItForMe.Contracts.Common;

namespace FixItForMe.Contracts.Emergency;

public record CreateEmergencyRequest(
    int CategoryId,
    string Description,
    double Latitude,
    double Longitude,
    string Address
);

public record EmergencyRequestDto(
    int Id,
    int CategoryId,
    string Description,
    string Address,
    RequestStatus Status,
    DateTime CreatedAt
);

public record EmergencyServiceDto(
    int Id,
    int CategoryId,
    string Name,
    decimal EmergencyFee,
    int EstimatedArrivalMinutes
);