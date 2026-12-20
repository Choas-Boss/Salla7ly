namespace FixItForMe.DataAccess.Entities;


public class RequestStatusHistory
{
    public long Id { get; set; }

    public long RepairRequestId { get; set; }
    public RepairRequest RepairRequest { get; set; } = null!;

    public RequestStatus? FromStatus { get; set; }
    public RequestStatus ToStatus { get; set; }

    public long? ChangedByUserId { get; set; }
    public string? Reason { get; set; }
    public DateTime ChangedAt { get; set; } = DateTime.UtcNow;
}