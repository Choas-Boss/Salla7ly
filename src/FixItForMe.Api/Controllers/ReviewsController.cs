using FixItForMe.Business.Interfaces;
using FixItForMe.Business.Validators;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Reviews;
using FluentValidation;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api")]
public class ReviewsController : ControllerBase
{
    private readonly IReviewService _reviewService;
    private readonly IValidator<CreateReviewRequest> _validator;

    public ReviewsController(
        IReviewService reviewService,
        IValidator<CreateReviewRequest> validator)
    {
        _reviewService = reviewService;
        _validator = validator;
    }

    [Authorize(Roles = "Client")]
    [HttpPost("reviews")]
    [ProducesResponseType<ReviewDto>(201)]
    [ProducesResponseType(400)]
    [ProducesResponseType(403)]
    [ProducesResponseType(404)]
    [ProducesResponseType(409)]
    public async Task<IActionResult> Create(
        CreateReviewRequest request,
        CancellationToken ct)
    {
        var validation = await _validator.ValidateAsync(request, ct);

        if (!validation.IsValid)
            return BadRequest(validation.Errors);

        var review = await _reviewService.CreateAsync(request, ct);

        return StatusCode(201, review);
    }

    [HttpGet("technicians/{id:long}/reviews")]
    [ProducesResponseType<PagedResult<ReviewDto>>(200)]
    public async Task<ActionResult<PagedResult<ReviewDto>>> GetTechnicianReviews(
        long id,
        [FromQuery] PaginationQuery pagination,
        CancellationToken ct)
    {
        var reviews = await _reviewService.GetTechnicianReviewsAsync(
            id,
            pagination.Page,
            pagination.PageSize,
            ct);

        return Ok(reviews);
    }
}