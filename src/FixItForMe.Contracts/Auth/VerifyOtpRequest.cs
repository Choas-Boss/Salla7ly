using FixItForMe.Contracts.Enums;

public record VerifyOtpRequest(string Phone, string Code, OtpPurpose Purpose);
