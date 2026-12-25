namespace FixItForMe.DataAccess.Entities;

public class Review
{
    public long Id { get; set; }

    public long RequestId { get; set; }
    public RepairRequest Request { get; set; } = null!;

    public long ClientId { get; set; }
    public User Client { get; set; } = null!;

    public long TechnicianId { get; set; }
    public User Technician { get; set; } = null!;

    public int Rating { get; set; }          // From 1 to 5 
    public string? Comment { get; set; }
    public bool IsHidden { get; set; }

    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;
}