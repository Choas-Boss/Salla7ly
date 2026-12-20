using Microsoft.AspNetCore.Mvc;
using Salla7ly.Offers.Services;
using System.Runtime.InteropServices;

namespace Salla7ly.Offers.Controllers;

[ApiController]
[Route("api/v1")]
public class OffersController : ControllerBase
{
    private readonly IOfferService _offerService;

    public OffersController(IOfferService offerService)
    {
        _offerService = offerService;
    }

    public record CreateOfferRequest(decimal BasePrice,
        DateTimeOffset PromisedArrivalAt, string? Note);

    [HttpPost("requests/{requestId}/offers")]
    public async Task<IActionResult> Create(long requestId, CreateOfferRequest body)
    {
        long technicianId = 12;

        try
        {
            var offer = await _offerService.CreateOfferAsync(
                requestId, technicianId, body.BasePrice,
                body.PromisedArrivalAt, body.Note);

            return Ok(offer);
        }
        catch (Exception ex)
        {
            return BadRequest(new { error = ex.Message });
        }
    }

    [HttpPost("offers/{id}/withdraw")]
    public async Task<IActionResult> Withdraw(long id)
    {
        long technicianId = 12;

        try
        {
            await _offerService.WithdrawOfferAsync(id, technicianId);
            return NoContent();
        }
        catch (Exception ex)
        {
            return BadRequest(new { error = ex.Message });
        }
    }

    [HttpGet("requests/{requestId}/offers")]
    public async Task<IActionResult> GetAll(long requestId, string sortBy = "price")
    {
        var offers = await _offerService.GetOffersForRequestAsync(requestId, sortBy);
        return Ok(offers);
    }

    [HttpPost("offers/{id}/accept")]
    public async Task<IActionResult> Accept(long id)
    {
        long clientId = 1; 

        try
        {
            await _offerService.AcceptOfferAsync(id, clientId);
            return NoContent();
        }
        catch (Exception ex)
        {
            return BadRequest(new { error = ex.Message });
        }
    }
}