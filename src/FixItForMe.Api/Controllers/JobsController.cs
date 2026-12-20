using System.Security.Claims;
using FixItForMe.Business.Exceptions;
using FixItForMe.Contracts.Jobs;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/jobs")]
public class JobsController(IJobService jobService) : ControllerBase
{
    // Track a request (client or the assigned technician)
    [HttpGet("{requestId:long}")]
    public async Task<ActionResult<JobDto>> Get(long requestId) =>
        Ok(await jobService.GetAsync(requestId, CurrentUserId()));

    // Technician starts the job (Accepted -> InProgress)
    [HttpPost("{requestId:long}/start")]
    public async Task<ActionResult<JobDto>> Start(long requestId) =>
        Ok(await jobService.StartAsync(requestId, CurrentUserId()));

    // Technician completes the job (InProgress -> Completed)
    [HttpPost("{requestId:long}/complete")]
    public async Task<ActionResult<JobDto>> Complete(long requestId) =>
        Ok(await jobService.CompleteAsync(requestId, CurrentUserId()));

    // Cost summary (still a stub, implemented with JobPartService)
    [HttpGet("{requestId:long}/cost-summary")]
    public ActionResult<JobCostSummaryDto> CostSummary(long requestId) =>
        Ok(new JobCostSummaryDto(requestId, 350m, 120m, 60m, 470m));

    // TEMPORARY: replace with Hesham's CurrentUser once auth is merged,
    // and remove the X-User-Id header fallback.
    private long CurrentUserId()
    {
        var claim = User.FindFirstValue(ClaimTypes.NameIdentifier);
        if (long.TryParse(claim, out var id)) return id;

        if (Request.Headers.TryGetValue("X-User-Id", out var header) && long.TryParse(header, out id))
            return id;

        throw new BusinessRuleException("User id is missing.");
    }
}