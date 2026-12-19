using FixItForMe.Api.Auth;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/technician")]
[Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
public class TechnicianController(ITechnicianService svc) : ControllerBase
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
}
