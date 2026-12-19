using FixItForMe.Contracts.Enums;

public interface ICurrentUser
{
    bool IsAuthenticated { get; }
    long? UserId { get; }
    UserRole? Role { get; }
    long RequiredUserId { get; }
}
