using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Offers;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Authorize]
[Route("api")]
public class OffersController(IOfferService offers) : AppControllerBase
{
    [HttpPost("offers")]
    [Authorize(Roles = "Technician")]
    public async Task<IActionResult> Create(CreateOfferDto dto, CancellationToken ct) =>
        Ok(await offers.CreateAsync(dto, ct));

    [HttpDelete("offers/{id:long}")]
    [Authorize(Roles = "Technician")]
    public async Task<IActionResult> Withdraw(long id, CancellationToken ct)
    {
        await offers.WithdrawAsync(id, ct);
        return NoContent();
    }

    [HttpGet("requests/{requestId:long}/offers")]
    [Authorize(Roles = "Client")]
    public async Task<IActionResult> List(long requestId, [FromQuery] string sortBy = "price", CancellationToken ct = default) =>
        Ok(await offers.GetForRequestAsync(requestId, sortBy, ct));

    [HttpPost("offers/{id:long}/accept")]
    [Authorize(Roles = "Client")]
    public async Task<IActionResult> Accept(long id, CancellationToken ct)
    {
        await offers.AcceptAsync(id, ct);
        return NoContent();
    }
}