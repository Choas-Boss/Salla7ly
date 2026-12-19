using FixItForMe.Business.Common;
using FixItForMe.Business.Exceptions;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using FluentValidation;
using Microsoft.EntityFrameworkCore;

public class AuthService(IGenericRepository<User> users, IGenericRepository<RefreshToken> refreshTokens, IUnitOfWork uow, IOtpService otp, ITokenService tokens, IValidator<RegisterRequest> registerValidator) : IAuthService
{
    public async Task RegisterAsync(RegisterRequest req, CancellationToken ct)
    {
        await registerValidator.ValidateAndThrowAsync(req, ct);

        PhoneNormalizer.TryNormalize(req.Phone, out var phone);

        var email = string.IsNullOrWhiteSpace(req.Email) ? null : req.Email.Trim().ToLowerInvariant();

        var existing = await users.Query()
            .Include(u => u.TechnicianProfile)
            .FirstOrDefaultAsync(u => u.PhoneE164 == phone, ct);

        if (existing?.PhoneVerifiedAt != null)
            throw new ConflictException("Phone number is already registered.");

        var existingId = existing?.Id ?? 0;

        if (email != null && await users.Query().AnyAsync(u => u.Email == email && u.Id != existingId, ct))
            throw new ConflictException("Email is already in use.");

        var hash = BCrypt.Net.BCrypt.HashPassword(req.Password);

        if (existing == null)
        {
            var user = new User
            {
                Role = req.Role,
                PhoneE164 = phone,
                FullName = req.FullName.Trim(),
                Email = email,
                PasswordHash = hash
            };

            if (req.Role == UserRole.Technician)
                user.TechnicianProfile = new TechnicianProfile();
            await users.AddAsync(user, ct);
        }
        else
        {
            existing.FullName = req.FullName.Trim();
            existing.Email = email;
            existing.PasswordHash = hash;
            existing.Role = req.Role;

            if (req.Role == UserRole.Technician && existing.TechnicianProfile == null)
                existing.TechnicianProfile = new TechnicianProfile();
        }

        await uow.SaveChangesAsync(ct);
        await otp.SendAsync(phone, OtpPurpose.Register, ct);
    }

    public async Task<AuthResponse> VerifyRegistrationAsync(VerifyOtpRequest req, CancellationToken ct)
    {
        if (req.Purpose != OtpPurpose.Register)
            throw new AppValidationException("Purpose must be Register.");

        var phone = Normalize(req.Phone);
        var user = await users.Query().FirstOrDefaultAsync(u => u.PhoneE164 == phone, ct)
                ?? throw new NotFoundException("Account not found.");

        await otp.VerifyAsync(phone, req.Code, OtpPurpose.Register, ct);

        user.PhoneVerifiedAt ??= DateTimeOffset.UtcNow;

        await uow.SaveChangesAsync(ct);

        return await IssueTokensAsync(user, ct);
    }

    public async Task ResendOtpAsync(ResendOtpRequest req, CancellationToken ct)
    {
        var phone = Normalize(req.Phone);
        var user = await users.Query()
            .FirstOrDefaultAsync(u => u.PhoneE164 == phone, ct);

        if (user == null)
            return;

        if (req.Purpose == OtpPurpose.Register && user.PhoneVerifiedAt != null)
            return;

        if (req.Purpose == OtpPurpose.ResetPassword && user.Status != AccountStatus.Active)
            return;

        await otp.SendAsync(phone, req.Purpose, ct);
    }

    public async Task<AuthResponse> LoginAsync(LoginRequest req, CancellationToken ct)
    {
        var phone = PhoneNormalizer.TryNormalize(req.Phone, out var p) ? p : "";

        var user = await users.Query().FirstOrDefaultAsync(u => u.PhoneE164 == phone, ct);

        if (user == null || !BCrypt.Net.BCrypt.Verify(req.Password, user.PasswordHash))
            throw new UnauthorizedException("Invalid phone or password.");

        if (user.Status != AccountStatus.Active)
            throw new ForbiddenException("Account is not active.");

        if (user.PhoneVerifiedAt == null)
            throw new ForbiddenException("Phone number is not verified.");

        return await IssueTokensAsync(user, ct);
    }

    public async Task<AuthResponse> RefreshAsync(RefreshRequest req, CancellationToken ct)
    {
        var hash = tokens.Hash(req.RefreshToken);

        var stored = await refreshTokens.Query()
            .Include(t => t.User)
            .FirstOrDefaultAsync(t => t.TokenHash == hash, ct)
                ?? throw new UnauthorizedException("Invalid refresh token.");

        if (stored.RevokedAt != null)
        {
            await tokens.RevokeAllAsync(stored.UserId, ct);
            throw new UnauthorizedException("Refresh token reuse detected.");
        }

        if (stored.ExpiresAt <= DateTimeOffset.UtcNow || stored.User.Status != AccountStatus.Active)
            throw new UnauthorizedException("Refresh token expired.");

        var response = await IssueTokensAsync(stored.User, ct);
        stored.RevokedAt = DateTimeOffset.UtcNow;
        stored.ReplacedByTokenHash = tokens.Hash(response.RefreshToken);

        await uow.SaveChangesAsync(ct);

        return response;
    }

    public async Task ResetPasswordAsync(ResetPasswordRequest req, CancellationToken ct)
    {
        var phone = Normalize(req.Phone);

        if (req.NewPassword is not { Length: >= 8 and <= 72 }
            || !req.NewPassword.Any(char.IsLetter)
            || !req.NewPassword.Any(char.IsDigit))
            throw new AppValidationException("Password must be 8-72 chars with a letter and a digit.");

        var user = await users.Query()
            .FirstOrDefaultAsync(u => u.PhoneE164 == phone, ct)
                ?? throw new BusinessRuleException("Invalid code.");

        await otp.VerifyAsync(phone, req.Code, OtpPurpose.ResetPassword, ct);

        user.PasswordHash = BCrypt.Net.BCrypt.HashPassword(req.NewPassword);

        await uow.SaveChangesAsync(ct);

        await tokens.RevokeAllAsync(user.Id, ct);
    }

    private async Task<AuthResponse> IssueTokensAsync(User user, CancellationToken ct)
    {
        var (access, exp) = tokens.CreateAccessToken(user);
        var (raw, entity) = tokens.CreateRefreshToken(user.Id);

        await refreshTokens.AddAsync(entity, ct);
        await uow.SaveChangesAsync(ct);

        return new AuthResponse(
            access,
            raw,
            exp,
            new UserInfoDto(user.Id, user.FullName, user.PhoneE164, user.Role));
    }

    private static string Normalize(string phone)
        => PhoneNormalizer.TryNormalize(phone, out var p)
            ? p
            : throw new AppValidationException("Invalid phone number.");
}
