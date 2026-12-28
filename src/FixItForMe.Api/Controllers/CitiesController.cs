
using Contracts.Cities;
using FixItForMe.DataAccess.Context;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Authorize]
[Route("api/cities")]
public class CitiesController : ControllerBase
{
    private readonly AppDbContext _db;

    public CitiesController(AppDbContext db)
    {
        _db = db;
    }

    [HttpGet]
    [ProducesResponseType(typeof(IReadOnlyList<CityDto>), StatusCodes.Status200OK)]
    public async Task<ActionResult<IReadOnlyList<CityDto>>> GetCities(
        CancellationToken ct)
    {
        var cities = await _db.Cities
            .AsNoTracking()
            .Where(city => city.IsActive)
            .OrderBy(city => city.NameAr)
            .Select(city => new CityDto(
                city.Id,
                city.NameEn,
                city.NameAr,
                city.Latitude,
                city.Longitude
            ))
            .ToListAsync(ct);

        return Ok(cities);
    }
}
