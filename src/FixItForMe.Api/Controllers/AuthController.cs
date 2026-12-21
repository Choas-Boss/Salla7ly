using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/auth")]
[AllowAnonymous]
public class AuthController(IAuthService auth) : ControllerBase
{
    [HttpPost("register")]
    public async Task<IActionResult> Register(RegisterRequest r, CancellationToken ct)
    {
        await auth.RegisterAsync(r, ct);

        return Ok(new
        {
            message = "Verification code sent."
        });
    }


    [HttpPost("verify-otp")]
    public async Task<ActionResult<AuthResponse>> Verify(VerifyOtpRequest r, CancellationToken ct)
        => await auth.VerifyRegistrationAsync(r, ct);


    [HttpPost("resend-otp")]
    public async Task<IActionResult> Resend(ResendOtpRequest r, CancellationToken ct)
    {
        await auth.ResendOtpAsync(r, ct);

        return Ok(new
        {
            message = "If the account exists, a code was sent."
        });
    }


    [HttpPost("login")]
    public async Task<ActionResult<AuthResponse>> Login(LoginRequest r, CancellationToken ct)
        => await auth.LoginAsync(r, ct);


    [HttpPost("refresh")]
    public async Task<ActionResult<AuthResponse>> Refresh(RefreshRequest r, CancellationToken ct)
        => await auth.RefreshAsync(r, ct);


    [HttpPost("reset-password")]
    public async Task<IActionResult> Reset(ResetPasswordRequest r, CancellationToken ct)
    {
        await auth.ResetPasswordAsync(r, ct);

        return NoContent();
    }
}


