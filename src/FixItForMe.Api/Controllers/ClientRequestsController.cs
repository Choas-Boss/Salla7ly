using Contracts.Requests;
using FluentValidation;
using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Common;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/client/requests")]
[Authorize(Roles = "Client")]
public class ClientRequestsController(
    IRepairRequestService service,
    IValidator<CreateRepairRequestDto> validator) : ControllerBase
{
    [HttpPost]
    [ProducesResponseType<RepairRequestDetailsDto>(201)]
    [ProducesResponseType(400)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    public async Task<ActionResult<RepairRequestDetailsDto>> Create(
        CreateRepairRequestDto dto,
        CancellationToken ct)
    {
        var validation = await validator.ValidateAsync(dto, ct);

        if (!validation.IsValid)
            return BadRequest(validation.Errors);

        var result = await service.CreateAsync(dto, ct);

        return CreatedAtAction(
            nameof(GetById),
            new { id = result.Id },
            result);
    }

    [HttpGet]
    [ProducesResponseType<PagedResult<RepairRequestSummaryDto>>(200)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    public async Task<ActionResult<PagedResult<RepairRequestSummaryDto>>> GetMine(
    [FromQuery] PaginationQuery query,
    CancellationToken ct)
    {
        var result = await service.GetMineAsync(
            query.Page,
            query.PageSize,
            ct);

        return Ok(result);
    }

    [HttpGet("{id:long}")]
    [ProducesResponseType<RepairRequestDetailsDto>(200)]
    [ProducesResponseType(404)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    public async Task<ActionResult<RepairRequestDetailsDto>> GetById(
        long id,
        CancellationToken ct)
    {
        var result = await service.GetDetailsAsync(id, ct);

        return Ok(result);
    }

    [HttpPost("{id:long}/cancel")]
    [ProducesResponseType(204)]
    [ProducesResponseType(400)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    [ProducesResponseType(404)]
    [ProducesResponseType(409)]
    [ProducesResponseType(422)]
    public async Task<IActionResult> Cancel(
    long id,
    [FromBody] CancelRequestDto dto,
    CancellationToken ct)
    {
        await service.CancelAsync(id, dto, ct);

        return NoContent();
    }
}
