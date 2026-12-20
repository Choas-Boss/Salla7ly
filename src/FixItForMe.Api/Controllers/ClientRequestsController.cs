using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Requests;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/client/requests")]
public class ClientRequestsController : ControllerBase
{
    [HttpPost]
    [ProducesResponseType<ClientRequestDto>(201)]
    public IActionResult Create(CreateClientRequest request)
        => StatusCode(501);

    [HttpGet]
    [ProducesResponseType<PagedResult<ClientRequestDto>>(200)]
    public IActionResult GetMine(
        [FromQuery] int page = 1,
        [FromQuery] int pageSize = 20)
        => StatusCode(501);

    [HttpGet("{id:int}")]
    [ProducesResponseType<ClientRequestDto>(200)]
    [ProducesResponseType(404)]
    public IActionResult GetById(int id)
        => StatusCode(501);

    [HttpPost("{id:int}/cancel")]
    [ProducesResponseType(204)]
    public IActionResult Cancel(int id)
        => StatusCode(501);
}
