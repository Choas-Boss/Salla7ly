using FixItForMe.Contracts.Emergency;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/emergency")]
public class EmergencyController(IEmergencyService emergencyService) : ControllerBase
{
    private readonly IEmergencyService _emergencyService = emergencyService;

    [HttpPost]
    [ProducesResponseType<EmergencyRequestDto>(201)]
    public async Task<IActionResult> CreateEmergency([FromBody] CreateEmergencyRequest request)
    {
        return StatusCode(501, new { message = "Not implemented yet" });
    }

    [HttpGet("{id:int}")]
    [ProducesResponseType<EmergencyRequestDto>(200)]
    [ProducesResponseType(404)]
    public async Task<IActionResult> GetEmergency(int id)
    {
        return StatusCode(501, new { message = "Not implemented yet" });
    }

    [HttpGet("services")]
    [ProducesResponseType<IReadOnlyList<EmergencyServiceDto>>(200)]
    public async Task<IActionResult> GetEmergencyServices()
    {
        var services = await _emergencyService.GetEmergencyServicesAsync();
        return Ok(services);
    }
}