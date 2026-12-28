using FixItForMe.Api.Auth;
using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Offers;
using FluentValidation;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/offers")]
[Authorize]
public class OffersController(
    IOfferService offerService,
    IValidator<CreateOfferDto> validator,
    ICurrentUser currentUser) : ControllerBase
{
    // Technician sends an offer on an open request
    [HttpPost]
    [Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
    [ProducesResponseType<OfferDto>(200)]
    [ProducesResponseType(400)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    [ProducesResponseType(404)]
    [ProducesResponseType(422)]
    public async Task<ActionResult<OfferDto>> Create(CreateOfferDto dto, CancellationToken ct)
    {
        var validation = await validator.ValidateAsync(dto, ct);

        if (!validation.IsValid)
            return BadRequest(validation.Errors);

        return Ok(await offerService.CreateAsync(dto, currentUser.RequiredUserId, ct));
    }

    // Technician lists their own offers, newest first
    [HttpGet("my")]
    [Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
    [ProducesResponseType<IReadOnlyList<OfferDto>>(200)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    public async Task<ActionResult<IReadOnlyList<OfferDto>>> MyOffers(CancellationToken ct = default)
        => Ok(await offerService.GetForTechnicianAsync(currentUser.RequiredUserId, ct));
    // Technician takes their own offer back
    [HttpPost("{id:long}/withdraw")]
    [Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
    [ProducesResponseType(204)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    [ProducesResponseType(404)]
    [ProducesResponseType(422)]
    public async Task<IActionResult> Withdraw(long id, CancellationToken ct)
    {
        await offerService.WithdrawAsync(id, currentUser.RequiredUserId, ct);

        return NoContent();
    }

    // Client accepts one offer on their own request
    [HttpPost("{id:long}/accept")]
    [Authorize(Policy = AuthorizationPolicies.ClientOnly)]
    [ProducesResponseType(204)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    [ProducesResponseType(404)]
    [ProducesResponseType(409)]
    [ProducesResponseType(422)]
    public async Task<IActionResult> Accept(long id, CancellationToken ct)
    {
        await offerService.AcceptAsync(id, currentUser.RequiredUserId, ct);

        return NoContent();
    }

    // Client lists the offers on their own request, sorted by price / time / rating
    [HttpGet("~/api/requests/{requestId:long}/offers")]
    [Authorize(Policy = AuthorizationPolicies.ClientOnly)]
    [ProducesResponseType<IReadOnlyList<OfferDto>>(200)]
    [ProducesResponseType(401)]
    [ProducesResponseType(403)]
    [ProducesResponseType(404)]
    [ProducesResponseType(422)]
    public async Task<ActionResult<IReadOnlyList<OfferDto>>> ForRequest(
        long requestId,
        [FromQuery] string sortBy = "price",
        CancellationToken ct = default)
        => Ok(await offerService.GetForRequestAsync(
            requestId, currentUser.RequiredUserId, sortBy, ct));
}
