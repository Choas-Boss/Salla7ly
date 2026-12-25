
using FixItForMe.Contracts.Common;

namespace FixItForMe.DataAccess.Entities;

public class RequestStatusHistory
{
    public long Id { get; set; }

    public long RequestId { get; set; }
    public RepairRequest Request { get; set; } = null!;

    public RequestStatus? FromStatus { get; set; }
    public RequestStatus ToStatus { get; set; }

    public long? ChangedByUserId { get; set; }
    public User? ChangedByUser { get; set; }

    public string? Reason { get; set; }

    public DateTimeOffset ChangedAt { get; set; } = DateTimeOffset.UtcNow;
}
