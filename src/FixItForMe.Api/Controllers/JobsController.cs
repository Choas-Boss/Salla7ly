using FixItForMe.Api.Auth;
using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Jobs;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/jobs")]
[Authorize]
public class JobsController(
    IJobService jobService,
    IJobPartService jobPartService,
    ICurrentUser currentUser) : ControllerBase
{
    [HttpGet("my")]
    [Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
    public async Task<ActionResult<IReadOnlyList<TechnicianJobSummaryDto>>> MyJobs()
    {
        var techId = currentUser.RequiredUserId;
        var jobs = await jobService.GetForTechnicianAsync(techId);

        var enriched = new List<TechnicianJobSummaryDto>(jobs.Count);
        foreach (var job in jobs)
        {
            var cost = await jobPartService.GetCostSummaryAsync(job.RequestId, techId);
            enriched.Add(job with
            {
                OfferPrice = cost.OfferPrice > 0 ? cost.OfferPrice : job.OfferPrice,
                ApprovedPartsTotal = cost.ApprovedPartsTotal,
                TotalCost = cost.TotalCost
            });
        }

        return Ok(enriched);
    }
    [HttpGet("{requestId:long}")]
    public async Task<ActionResult<JobDto>> Get(long requestId) =>
        Ok(await jobService.GetAsync(requestId, currentUser.RequiredUserId));

    [HttpPost("{requestId:long}/start")]
    [Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
    public async Task<ActionResult<JobDto>> Start(long requestId) =>
        Ok(await jobService.StartAsync(requestId, currentUser.RequiredUserId));

    [HttpPost("{requestId:long}/complete")]
    [Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
    public async Task<ActionResult<JobDto>> Complete(long requestId) =>
        Ok(await jobService.CompleteAsync(requestId, currentUser.RequiredUserId));

    [HttpPost("{requestId:long}/confirm-complete")]
    [Authorize(Policy = AuthorizationPolicies.ClientOnly)]
    public async Task<ActionResult<JobDto>> ConfirmComplete(long requestId) =>
        Ok(await jobService.ConfirmCompleteAsync(requestId, currentUser.RequiredUserId));
    [HttpGet("{requestId:long}/cost-summary")]
    public async Task<ActionResult<JobCostSummaryDto>> CostSummary(long requestId) =>
        Ok(await jobPartService.GetCostSummaryAsync(requestId, currentUser.RequiredUserId));

    [HttpGet("{requestId:long}/address")]
    [Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
    public async Task<ActionResult<AssignedJobAddressDto>> GetAddress(long requestId) =>
        Ok(await jobService.GetAssignedJobAddressAsync(requestId, currentUser.RequiredUserId));
}