using FixItForMe.Business.Services.Catalog;
using FixItForMe.Contracts.Catalog;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/catalog")]
public class CatalogController(ICatalogService catalogService) : ControllerBase
{
    [HttpGet("categories")]
    [ProducesResponseType<IReadOnlyList<CategoryDto>>(200)]
    public async Task<IActionResult> GetCategories()
    {
        var categories = await catalogService.GetCategoriesAsync();
        return Ok(categories);
    }

    [HttpGet("categories/{categoryId:int}/services")]
    [ProducesResponseType<IReadOnlyList<ServiceDto>>(200)]
    [ProducesResponseType(404)]
    public async Task<IActionResult> GetServices(int categoryId)
    {
        var services = await catalogService.GetServicesByCategoryAsync(categoryId);
        return Ok(services);
    }

    [HttpGet("services/{id:int}")]
    [ProducesResponseType<ServiceDto>(200)]
    [ProducesResponseType(404)]
    public async Task<IActionResult> GetService(int id)
    {
        var service = await catalogService.GetServiceByIdAsync(id);
        return Ok(service);
    }
}