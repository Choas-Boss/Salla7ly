using FixItForMe.Contracts.Jobs;
using Microsoft.AspNetCore.Mvc;
using FixItForMe.Api.Auth;
using Microsoft.AspNetCore.Authorization;
using FixItForMe.Business.Interfaces;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/jobs")]
public class JobsController(
    IJobService jobService,
    IJobPartService jobPartService,
    ICurrentUser currentUser) : AppControllerBase
{
    [HttpGet("{requestId:long}")]
    public async Task<ActionResult<JobDto>> Get(long requestId) =>
        Ok(await jobService.GetAsync(requestId, CurrentUserId()));

    [HttpPost("{requestId:long}/start")]
    public async Task<ActionResult<JobDto>> Start(long requestId) =>
        Ok(await jobService.StartAsync(requestId, CurrentUserId()));

    [HttpPost("{requestId:long}/complete")]
    public async Task<ActionResult<JobDto>> Complete(long requestId) =>
        Ok(await jobService.CompleteAsync(requestId, CurrentUserId()));

    [HttpGet("{requestId:long}/cost-summary")]
    public async Task<ActionResult<JobCostSummaryDto>> CostSummary(long requestId) =>
        Ok(await jobPartService.GetCostSummaryAsync(requestId, CurrentUserId()));

    [HttpGet("{requestId:long}/address")]
    [Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
    public async Task<ActionResult<AssignedJobAddressDto>> GetAddress(long requestId) =>
        Ok(await jobService.GetAssignedJobAddressAsync(requestId, currentUser.RequiredUserId));
}