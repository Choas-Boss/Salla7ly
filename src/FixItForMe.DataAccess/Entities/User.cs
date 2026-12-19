using FixItForMe.Contracts.Enums;

namespace FixItForMe.DataAccess.Entities;

public class User
{
    public long Id { get; set; }
    public UserRole Role { get; set; }
    public string PhoneE164 { get; set; } = "";
    public string FullName { get; set; } = "";
    public string? Email { get; set; }
    public string PasswordHash { get; set; } = "";
    public DateTimeOffset? PhoneVerifiedAt { get; set; }
    public AccountStatus Status { get; set; } = AccountStatus.Active;
    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;
    public DateTimeOffset UpdatedAt { get; set; } = DateTimeOffset.UtcNow;
    public TechnicianProfile? TechnicianProfile { get; set; }
}
