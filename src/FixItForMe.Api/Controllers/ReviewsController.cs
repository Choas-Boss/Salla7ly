using FixItForMe.Contracts.Reviews;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/reviews")]
public class ReviewsController : ControllerBase
{
    [HttpPost]
    [ProducesResponseType<ReviewDto>(201)]
    public IActionResult Create(CreateReviewRequest request)
        => StatusCode(501);

    [HttpGet("request/{requestId:int}")]
    [ProducesResponseType<ReviewDto>(200)]
    [ProducesResponseType(404)]
    public IActionResult GetByRequest(int requestId)
        => StatusCode(501);
}
