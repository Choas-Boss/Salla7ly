namespace FixItForMe.DataAccess.Entities;

public class RepairRequest
{
    public long Id { get; set; }

    public long ClientId { get; set; }
    public User Client { get; set; } = null!;

    public long CityId { get; set; }
    public City City { get; set; } = null!;

    public long CategoryId { get; set; }
    public Category Category { get; set; } = null!;

    public string Description { get; set; } = string.Empty;
    public bool IsEmergency { get; set; }

    public long? HazardTypeId { get; set; }
    public HazardType? HazardType { get; set; }

    public RequestStatus Status { get; set; } = RequestStatus.Open;

    public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
    public DateTime? UpdatedAt { get; set; }

    public byte[] RowVersion { get; set; } = null!;   

    public RequestAddress Address { get; set; } = null!;
    public ICollection<RequestStatusHistory> StatusHistory { get; set; } = new List<RequestStatusHistory>();
}