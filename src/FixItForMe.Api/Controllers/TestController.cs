
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/[controller]")]
public class TestController : ControllerBase
{
    [HttpGet]
    public IActionResult Get()
    {
        return Ok("FixItForMe API is working!");
    }
}
