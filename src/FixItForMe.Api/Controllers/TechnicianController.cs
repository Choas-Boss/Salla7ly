using FixItForMe.Api.Auth;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Contracts.Requests;
using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Technicians;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/technician")]
[Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
public class TechnicianController(
    ITechnicianService svc,
    IRepairRequestService repairRequestService) : ControllerBase
{
    [HttpGet("profile")]
    public Task<TechnicianProfileDto> Get(CancellationToken ct)
        => svc.GetMyProfileAsync(ct);


    [HttpPut("profile")]
    public Task<TechnicianProfileDto> Put(UpdateTechnicianProfileDto d, CancellationToken ct)
        => svc.UpdateMyProfileAsync(d, ct);


    [HttpPut("coverage")]
    public Task<TechnicianProfileDto> Coverage(UpdateCoverageDto d, CancellationToken ct)
        => svc.UpdateCoverageAsync(d, ct);

    [HttpGet("feed")]
    [ProducesResponseType<PagedResult<OpenRequestFeedItemDto>>(200)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    public async Task<ActionResult<PagedResult<OpenRequestFeedItemDto>>> GetOpenFeed(
    [FromQuery] OpenFeedFilterDto filter,
    CancellationToken ct)
    {
        var result = await repairRequestService.GetOpenFeedAsync(filter, ct);
        return Ok(result);
    }
}
