using FixItForMe.Contracts.Common;

namespace FixItForMe.Contracts.Emergency;

public record CreateEmergencyRequest(
    long CategoryId,
    string Description,
    double Latitude,
    double Longitude,
    string Address
);

public record EmergencyRequestDto(
    int Id,
    long CategoryId,
    string Description,
    string Address,
    RequestStatus Status,
    DateTime CreatedAt
);

public record EmergencyServiceDto(
    int Id,
    long CategoryId,
    string Name,
    decimal EmergencyFee,
    int EstimatedArrivalMinutes
);