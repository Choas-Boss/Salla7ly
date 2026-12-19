using FixItForMe.Business.Services.Emergency;
using FixItForMe.Contracts.Emergency;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/emergency")]
public class EmergencyController(IEmergencyService emergencyService) : ControllerBase
{
    [HttpPost]
    [ProducesResponseType<EmergencyRequestDto>(201)]
    public IActionResult Create(CreateEmergencyRequest request)
        => StatusCode(501);

    [HttpGet("{id:int}")]
    [ProducesResponseType<EmergencyRequestDto>(200)]
    [ProducesResponseType(404)]
    public IActionResult GetById(int id)
        => StatusCode(501);

    [HttpGet("services")]
    [ProducesResponseType<IReadOnlyList<EmergencyServiceDto>>(200)]
    public async Task<IActionResult> GetServices()
    {
        var services = await emergencyService.GetEmergencyServicesAsync();
        return Ok(services);
    }
}