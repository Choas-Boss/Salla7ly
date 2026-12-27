using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Api.Controllers;

public record AccountDto(string FullName, string? Email);

[ApiController]
[Authorize]
[Route("api/account")]
public class AccountController(AppDbContext db, ICurrentUser currentUser) : ControllerBase
{
    [HttpGet("me")]
    public async Task<ActionResult<AccountDto>> Me(CancellationToken ct)
    {
        var id = currentUser.RequiredUserId;
        var user = await db.Users.FirstAsync(u => u.Id == id, ct);
        return new AccountDto(user.FullName, user.Email);
    }

    [HttpPut("me")]
    public async Task<ActionResult<AccountDto>> Update(AccountDto dto, CancellationToken ct)
    {
        var id = currentUser.RequiredUserId;
        var name = dto.FullName?.Trim() ?? "";
        var email = string.IsNullOrWhiteSpace(dto.Email) ? null : dto.Email.Trim();

        if (name.Length is 0 or > 200)
            return BadRequest(new { detail = "Name is required (max 200 characters)." });
        if (email != null && (email.Length > 256 || !email.Contains('@')))
            return BadRequest(new { detail = "Email is not valid." });
        if (email != null && await db.Users.AnyAsync(u => u.Email == email && u.Id != id, ct))
            return Conflict(new { detail = "Email is already used." });

        var user = await db.Users.FirstAsync(u => u.Id == id, ct);
        user.FullName = name;
        user.Email = email;
        await db.SaveChangesAsync(ct);
        return new AccountDto(user.FullName, user.Email);
    }
}