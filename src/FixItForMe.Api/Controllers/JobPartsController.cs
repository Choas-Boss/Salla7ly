using FixItForMe.Api.Auth;
using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Jobs;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/jobs/{requestId:long}/parts")]
[Authorize]
public class JobPartsController(
    IJobPartService jobPartService,
    ICurrentUser currentUser) : ControllerBase
{
    // List parts (client or assigned technician)
    [HttpGet]
    public async Task<ActionResult<IReadOnlyList<JobPartDto>>> List(long requestId) =>
        Ok(await jobPartService.ListAsync(requestId, currentUser.RequiredUserId));

    // Technician proposes a part
    [HttpPost]
    [Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
    public async Task<ActionResult<JobPartDto>> Propose(long requestId, ProposePartRequest request) =>
        Ok(await jobPartService.ProposeAsync(requestId, currentUser.RequiredUserId, request));

    // Client approves or rejects a part
    [HttpPost("{partId:long}/decision")]
    [Authorize(Policy = AuthorizationPolicies.ClientOnly)]
    public async Task<ActionResult<JobPartDto>> Decide(long requestId, long partId, DecidePartRequest request) =>
        Ok(await jobPartService.DecideAsync(requestId, partId, currentUser.RequiredUserId, request));
}