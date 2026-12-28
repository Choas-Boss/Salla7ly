using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;

namespace FixItForMe.Contracts.Jobs;


public record JobStatusHistoryItemDto(
    RequestStatus? FromStatus,
    RequestStatus ToStatus,
    DateTimeOffset ChangedAt
);

public record JobDto(
    long RequestId,
    string Title,
    RequestStatus Status,
    long? TechnicianId,
    string? TechnicianName,
    decimal? AcceptedPrice,
    IReadOnlyList<JobStatusHistoryItemDto> History
);


public record ProposePartRequest(
    string Name,
    decimal UnitPrice,
    int Quantity
);

public record DecidePartRequest(
    bool Approve
);

public record JobPartDto(
    long Id,
    long RequestId,
    string Name,
    decimal UnitPrice,
    int Quantity,
    decimal LineTotal,
    JobPartStatus Status,
    DateTimeOffset CreatedAt,
    DateTimeOffset? DecidedAt
);


public record JobCostSummaryDto(
    long RequestId,
    decimal OfferPrice,
    decimal ApprovedPartsTotal,
    decimal PendingPartsTotal,
    decimal TotalCost
);

public record AssignedJobAddressDto(
    long RequestId,
    string Street,
    string Details,
    double? Latitude,
    double? Longitude
);
public record TechnicianJobSummaryDto(
    long RequestId,
    string Title,
    string ClientName,
    RequestStatus Status,
    decimal OfferPrice,
    decimal ApprovedPartsTotal,
    decimal TotalCost,
    DateTimeOffset UpdatedAt
);