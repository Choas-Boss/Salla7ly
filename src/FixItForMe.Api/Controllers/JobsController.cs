using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Jobs;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/jobs")]
public class JobsController : ControllerBase
{
    // Track a request (client or the assigned technician)
    [HttpGet("{requestId:long}")]
    public ActionResult<JobDto> Get(long requestId) =>
        Ok(new JobDto(
            requestId, "Kitchen water leak", RequestStatus.InProgress,
            7, "Ahmed Mohamed", 350m,
            new List<JobStatusHistoryItemDto>
            {
                new(RequestStatus.Pending, RequestStatus.Accepted, DateTimeOffset.UtcNow.AddHours(-5)),
                new(RequestStatus.Accepted, RequestStatus.InProgress, DateTimeOffset.UtcNow.AddHours(-1))
            }));

    // Technician starts the job (Accepted -> InProgress)
    [HttpPost("{requestId:long}/start")]
    public ActionResult<JobDto> Start(long requestId) => Get(requestId);

    // Technician completes the job (InProgress -> Completed)
    [HttpPost("{requestId:long}/complete")]
    public ActionResult<JobDto> Complete(long requestId) => Get(requestId);

    // Cost summary
    [HttpGet("{requestId:long}/cost-summary")]
    public ActionResult<JobCostSummaryDto> CostSummary(long requestId) =>
        Ok(new JobCostSummaryDto(requestId, 350m, 120m, 60m, 470m));
}