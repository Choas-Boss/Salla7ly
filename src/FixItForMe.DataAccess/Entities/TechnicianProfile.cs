using FixItForMe.Contracts.Enums;

namespace FixItForMe.DataAccess.Entities;

public class TechnicianProfile
{
    public long UserId { get; set; }
    public User User { get; set; } = null!;

    public string? Bio { get; set; }
    public short? YearsExperience { get; set; }

    public VerificationStatus VerificationStatus { get; set; }
        = VerificationStatus.Unverified;

    public DateTimeOffset? VerifiedAt { get; set; }

    public long? VerifiedById { get; set; }
    public User? VerifiedBy { get; set; }

    public string? StatusReason { get; set; }
    public bool AcceptsEmergencies { get; set; }

    // Geographic center selected by the technician.
    public double? CoverageLatitude { get; set; }
    public double? CoverageLongitude { get; set; }

    // Maximum distance from the coverage center, in kilometers.
    public int? CoverageRadiusKm { get; set; }

    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;
    public DateTimeOffset UpdatedAt { get; set; } = DateTimeOffset.UtcNow;

    public ICollection<TechnicianCategory> Categories { get; set; }
        = new List<TechnicianCategory>();

    public ICollection<TechnicianCity> Cities { get; set; }
        = new List<TechnicianCity>();

    public ICollection<VerificationDocument> Documents { get; set; }
        = new List<VerificationDocument>();
}
