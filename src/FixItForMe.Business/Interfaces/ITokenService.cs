using FixItForMe.DataAccess.Entities;

public interface ITokenService
{
    (string Token, DateTimeOffset ExpiresAt) CreateAccessToken(User user);
    (string Raw, RefreshToken Entity) CreateRefreshToken(long userId);
    string Hash(string raw);
    Task RevokeAllAsync(long userId, CancellationToken ct = default);
}
