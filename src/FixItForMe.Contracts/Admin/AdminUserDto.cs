using FixItForMe.Contracts.Enums;

public record AdminUserDto(long Id, string FullName, string Phone, UserRole Role, AccountStatus Status, DateTimeOffset CreatedAt);