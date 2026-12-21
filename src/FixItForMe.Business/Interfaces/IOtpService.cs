using FixItForMe.Contracts.Enums;

public interface IOtpService
{
    Task SendAsync(string phone, OtpPurpose purpose, CancellationToken ct = default);
    Task VerifyAsync(string phone, string code, OtpPurpose purpose, CancellationToken ct = default); // بترمي exception لو غلط
}
