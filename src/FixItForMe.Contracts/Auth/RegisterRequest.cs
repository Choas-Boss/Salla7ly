using FixItForMe.Contracts.Enums;
public record RegisterRequest(string FullName, string Phone, string? Email, string Password, UserRole Role);
