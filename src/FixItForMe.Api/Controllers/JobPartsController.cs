using FixItForMe.Contracts.Enums;
using FixItForMe.Contracts.Jobs;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/jobs/{requestId:long}/parts")]
public class JobPartsController : ControllerBase
{
    // List parts
    [HttpGet]
    public ActionResult<IReadOnlyList<JobPartDto>> List(long requestId) =>
        Ok(new List<JobPartDto>
        {
            new(1, requestId, "Water valve", 60m, 2, 120m,
                JobPartStatus.Approved, DateTimeOffset.UtcNow.AddHours(-2), DateTimeOffset.UtcNow.AddHours(-1)),
            new(2, requestId, "Hose", 60m, 1, 60m,
                JobPartStatus.Proposed, DateTimeOffset.UtcNow.AddMinutes(-20), null)
        });

    // Technician proposes a part
    [HttpPost]
    public ActionResult<JobPartDto> Propose(long requestId, ProposePartRequest request) =>
        Ok(new JobPartDto(3, requestId, request.Name, request.UnitPrice, request.Quantity,
            request.UnitPrice * request.Quantity, JobPartStatus.Proposed, DateTimeOffset.UtcNow, null));

    // Client approves or rejects a part
    [HttpPost("{partId:long}/decision")]
    public ActionResult<JobPartDto> Decide(long requestId, long partId, DecidePartRequest request) =>
        Ok(new JobPartDto(partId, requestId, "Water valve", 60m, 2, 120m,
            request.Approve ? JobPartStatus.Approved : JobPartStatus.Rejected,
            DateTimeOffset.UtcNow.AddHours(-2), DateTimeOffset.UtcNow));
}