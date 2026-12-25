using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Security.Cryptography;
using System.Text;
using FixItForMe.Business.Options;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Options;
using Microsoft.IdentityModel.Tokens;

public class TokenService(IOptions<JwtOptions> opt, IGenericRepository<RefreshToken> repo)
    : ITokenService
{
    public (string, DateTimeOffset) CreateAccessToken(User u)
    {
        var o = opt.Value;
        var exp = DateTimeOffset.UtcNow.AddMinutes(o.AccessTokenMinutes);

        var claims = new[]
        {
            new Claim(JwtRegisteredClaimNames.Sub, u.Id.ToString()),
            new Claim("role", u.Role.ToString()),
            new Claim("name", u.FullName),
            new Claim(JwtRegisteredClaimNames.Jti, Guid.NewGuid().ToString())
        };

        var creds = new SigningCredentials(
            new SymmetricSecurityKey(Encoding.UTF8.GetBytes(o.Key)),
            SecurityAlgorithms.HmacSha256);
        var jwt = new JwtSecurityToken(
            o.Issuer,
            o.Audience,
            claims,
            expires: exp.UtcDateTime,
            signingCredentials: creds);

        return (new JwtSecurityTokenHandler().WriteToken(jwt), exp);
    }

    public (string, RefreshToken) CreateRefreshToken(long userId)
    {
        var raw = Convert.ToBase64String(RandomNumberGenerator.GetBytes(64));

        return (
            raw,
            new RefreshToken
            {
                UserId = userId,
                TokenHash = Hash(raw),
                ExpiresAt = DateTimeOffset.UtcNow.AddDays(opt.Value.RefreshTokenDays)
            });
    }

    public string Hash(string raw)
        => Convert.ToHexString(SHA256.HashData(Encoding.UTF8.GetBytes(raw)));

    public async Task RevokeAllAsync(long userId, CancellationToken ct = default)
    {
        var now = DateTimeOffset.UtcNow;

        await repo.Query()
            .Where(t => t.UserId == userId && t.RevokedAt == null)
            .ExecuteUpdateAsync(s => s.SetProperty(t => t.RevokedAt, now), ct);
    }
}
