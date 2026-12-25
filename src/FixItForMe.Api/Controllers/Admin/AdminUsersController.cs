using FixItForMe.Api.Auth;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/admin/users")]
[Authorize(Policy = AuthorizationPolicies.AdminOnly)]
public class AdminUsersController(IAdminService admin) : ControllerBase
{
    [HttpGet]
    public Task<PagedResult<AdminUserDto>> List([FromQuery] UserRole? role, [FromQuery] AccountStatus? status, [FromQuery] PaginationQuery q, CancellationToken ct)
        => admin.GetUsersAsync(role, status, q, ct);


    [HttpPut("{id:long}/status")]
    public async Task<IActionResult> SetStatus(long id, SetAccountStatusDto d, CancellationToken ct)
    {
        await admin.SetAccountStatusAsync(id, d, ct);

        return NoContent();
    }
}