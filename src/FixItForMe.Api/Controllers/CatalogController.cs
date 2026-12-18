using FixItForMe.Contracts.Catalog;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/catalog")]
public class CatalogController : ControllerBase
{
    [HttpGet("categories")]
    [ProducesResponseType<IReadOnlyList<CategoryDto>>(200)]
    public IActionResult GetCategories()
        => StatusCode(StatusCodes.Status501NotImplemented);

    [HttpGet("categories/{categoryId:int}/services")]
    [ProducesResponseType<IReadOnlyList<ServiceDto>>(200)]
    public IActionResult GetServices(int categoryId)
        => StatusCode(StatusCodes.Status501NotImplemented);

    [HttpGet("services/{id:int}")]
    [ProducesResponseType<ServiceDto>(200)]
    [ProducesResponseType(404)]
    public IActionResult GetService(int id)
        => StatusCode(StatusCodes.Status501NotImplemented);
}
