using Contracts.Requests;
using FluentValidation;
using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Common;
using LegacyClientRequestDto = FixItForMe.Contracts.Requests.ClientRequestDto;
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
    [ProducesResponseType<PagedResult<LegacyClientRequestDto>>(200)]
    public IActionResult GetMine(
    [FromQuery] int page = 1,
    [FromQuery] int pageSize = 20)
    => StatusCode(501);

    [HttpGet("{id:long}")]
    [ProducesResponseType<LegacyClientRequestDto>(200)]
    [ProducesResponseType(404)]
    public IActionResult GetById(long id)
        => StatusCode(501);

    [HttpPost("{id:int}/cancel")]
    [ProducesResponseType(204)]
    public IActionResult Cancel(int id)
        => StatusCode(501);
}
