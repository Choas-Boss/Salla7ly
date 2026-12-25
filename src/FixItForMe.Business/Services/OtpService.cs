using System.Security.Cryptography;
using System.Text;
using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Options;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Options;

public class OtpService(IGenericRepository<PhoneVerification> repo, IUnitOfWork uow, ISmsSender sms, IOptions<OtpOptions> opt)
    : IOtpService
{
    public async Task SendAsync(string phone, OtpPurpose purpose, CancellationToken ct = default)
    {
        var o = opt.Value;
        var now = DateTimeOffset.UtcNow;
        var last = await repo.Query()
            .Where(x => x.PhoneE164 == phone && x.Purpose == purpose)
            .OrderByDescending(x => x.CreatedAt).FirstOrDefaultAsync(ct);

        if (last != null && last.CreatedAt > now.AddSeconds(-o.ResendCooldownSeconds))
            throw new BusinessRuleException("Please wait before requesting a new code.");

        var code = RandomNumberGenerator.GetInt32(0, (int)Math.Pow(10, o.Length))
            .ToString()
            .PadLeft(o.Length, '0');

        await repo.AddAsync(
            new PhoneVerification
            {
                PhoneE164 = phone,
                Purpose = purpose,
                CodeHash = Hash(phone, code),
                ExpiresAt = now.AddMinutes(o.ExpiryMinutes)
            },
            ct);

        await uow.SaveChangesAsync(ct);

        await sms.SendAsync(phone, $"Fix It for Me verification code: {code}", ct);
    }

    public async Task VerifyAsync(string phone, string code, OtpPurpose purpose, CancellationToken ct = default)
    {
        var rec = await repo.Query()
            .Where(x => x.PhoneE164 == phone && x.Purpose == purpose && x.ConsumedAt == null)
            .OrderByDescending(x => x.CreatedAt)
            .FirstOrDefaultAsync(ct);

        if (rec == null || rec.ExpiresAt < DateTimeOffset.UtcNow)
            throw new BusinessRuleException("Code expired or not found.");

        if (rec.Attempts >= opt.Value.MaxAttempts)
            throw new BusinessRuleException("Too many attempts. Request a new code.");

        rec.Attempts++;

        var ok = CryptographicOperations.FixedTimeEquals(
            Encoding.UTF8.GetBytes(rec.CodeHash),
            Encoding.UTF8.GetBytes(Hash(phone, code)));

        if (ok) rec.ConsumedAt = DateTimeOffset.UtcNow;
            await uow.SaveChangesAsync(ct);

        if (!ok)
            throw new BusinessRuleException("Invalid code.");
    }

    private string Hash(string phone, string code)
        => Convert.ToHexString(
            HMACSHA256.HashData(
                Encoding.UTF8.GetBytes(opt.Value.HashKey),
                Encoding.UTF8.GetBytes($"{phone}:{code}")));
}
