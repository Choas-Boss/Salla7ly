using FixItForMe.Contracts.Enums;

namespace FixItForMe.DataAccess.Entities;

public class JobPart
{
    public long Id { get; set; }

    public long RequestId { get; set; }
    public RepairRequest Request { get; set; } = null!;

    public string Name { get; set; } = "";
    public decimal UnitPrice { get; set; }
    public int Quantity { get; set; } = 1;
    public JobPartStatus Status { get; set; } = JobPartStatus.Proposed;

    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;
    public DateTimeOffset? DecidedAt { get; set; }   
}