
using FixItForMe.Contracts.Common;

namespace FixItForMe.DataAccess.Entities;

public class RepairRequest
{
    public long Id { get; set; }

    public long ClientId { get; set; }
    public User Client { get; set; } = null!;

    public long? AssignedTechnicianId { get; set; }
    public User? AssignedTechnician { get; set; }

    public long CityId { get; set; }
    public City City { get; set; } = null!;

    public long CategoryId { get; set; }
    public Category Category { get; set; } = null!;

    public int? ServiceId { get; set; }
    public Service? Service { get; set; }

    public string Title { get; set; } = "";
    public string Description { get; set; } = "";
    public bool IsEmergency { get; set; }

    public long? HazardTypeId { get; set; }
    public HazardType? HazardType { get; set; }

    public RequestStatus Status { get; set; } = RequestStatus.Pending;

    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;
    public DateTimeOffset UpdatedAt { get; set; } = DateTimeOffset.UtcNow;

    public byte[] RowVersion { get; set; } = null!;

    public RequestAddress Address { get; set; } = null!;

    public ICollection<RequestStatusHistory> StatusHistory { get; set; }
        = new List<RequestStatusHistory>();
}
