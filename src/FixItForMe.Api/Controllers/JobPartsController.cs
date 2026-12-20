using FixItForMe.Contracts.Jobs;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/jobs/{requestId:long}/parts")]
public class JobPartsController(IJobPartService jobPartService) : AppControllerBase
{
    // List parts (client or assigned technician)
    [HttpGet]
    public async Task<ActionResult<IReadOnlyList<JobPartDto>>> List(long requestId) =>
        Ok(await jobPartService.ListAsync(requestId, CurrentUserId()));

    // Technician proposes a part
    [HttpPost]
    public async Task<ActionResult<JobPartDto>> Propose(long requestId, ProposePartRequest request) =>
        Ok(await jobPartService.ProposeAsync(requestId, CurrentUserId(), request));

    // Client approves or rejects a part
    [HttpPost("{partId:long}/decision")]
    public async Task<ActionResult<JobPartDto>> Decide(long requestId, long partId, DecidePartRequest request) =>
        Ok(await jobPartService.DecideAsync(requestId, partId, CurrentUserId(), request));
}