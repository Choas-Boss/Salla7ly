using FixItForMe.Contracts.Enums;

namespace FixItForMe.DataAccess.Entities;

public class PhoneVerification
{
    public long Id { get; set; }
    public string PhoneE164 { get; set; } = "";
    public string CodeHash { get; set; } = "";
    public OtpPurpose Purpose { get; set; }
    public DateTimeOffset ExpiresAt { get; set; }
    public short Attempts { get; set; }
    public DateTimeOffset? ConsumedAt { get; set; }
    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;
}
