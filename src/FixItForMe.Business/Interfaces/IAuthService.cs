public interface IAuthService
{
    Task RegisterAsync(RegisterRequest r, CancellationToken ct);
    Task<AuthResponse> VerifyRegistrationAsync(VerifyOtpRequest r, CancellationToken ct);
    Task ResendOtpAsync(ResendOtpRequest r, CancellationToken ct);
    Task<AuthResponse> LoginAsync(LoginRequest r, CancellationToken ct);
    Task<AuthResponse> RefreshAsync(RefreshRequest r, CancellationToken ct);
    Task ResetPasswordAsync(ResetPasswordRequest r, CancellationToken ct);
}
