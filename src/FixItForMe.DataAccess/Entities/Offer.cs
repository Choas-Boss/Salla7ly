using FixItForMe.Contracts.Enums;

namespace FixItForMe.DataAccess.Entities;

public class Offer
{
    public long Id { get; set; }

    public long RequestId { get; set; }
    public RepairRequest Request { get; set; } = null!;

    public long TechnicianId { get; set; }
    public User Technician { get; set; } = null!;

    public decimal Price { get; set; }
    public int EstimatedHours { get; set; }
    public string? Note { get; set; }
    public OfferStatus Status { get; set; } = OfferStatus.Pending;

    public byte[] RowVersion { get; set; } = null!;

    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;
}