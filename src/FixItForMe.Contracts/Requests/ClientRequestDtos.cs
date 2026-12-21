using FixItForMe.Contracts.Common;

namespace FixItForMe.Contracts.Requests;

public record CreateClientRequest(
    int ServiceId,
    string Description,
    DateTime PreferredDate,
    string Address
);

public record ClientRequestDto(
    int Id,
    int ServiceId,
    string Description,
    DateTime PreferredDate,
    string Address,
    RequestStatus Status,
    DateTime CreatedAt
);
