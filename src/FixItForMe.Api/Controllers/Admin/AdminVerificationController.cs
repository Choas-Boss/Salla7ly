using FixItForMe.Api.Auth;
using FixItForMe.Contracts.Common;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using FixItForMe.Business.Interfaces;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/admin/verification")]
[Authorize(Policy = AuthorizationPolicies.AdminOnly)]
public class AdminVerificationController(
    IAdminService admin,
    ITechnicianService tech) : ControllerBase
{
    [HttpGet("queue")]
    public Task<PagedResult<AdminDocumentQueueItemDto>> Queue([FromQuery] PaginationQuery q, CancellationToken ct)
        => admin.GetPendingDocumentsAsync(q, ct);


    [HttpGet("documents/{id:long}/file")]
    public async Task<IActionResult> Download(long id, CancellationToken ct)
    {
        var (stream, type) = await admin.OpenDocumentAsync(id, ct);

        return File(stream, type);
    }


    [HttpPost("documents/{id:long}/review")]
    public Task<VerificationDocumentDto> Review(long id, ReviewDocumentDto d, CancellationToken ct)
        => admin.ReviewDocumentAsync(id, d, ct);


    [HttpGet("technicians/{id:long}")]
    public Task<TechnicianProfileDto> Technician(long id, CancellationToken ct)
        => tech.GetProfileAsync(id, ct);


    [HttpPut("technicians/{id:long}/status")]
    public Task<TechnicianProfileDto> SetStatus(long id, SetVerificationStatusDto d, CancellationToken ct)
        => admin.SetVerificationStatusAsync(id, d, ct);
}
