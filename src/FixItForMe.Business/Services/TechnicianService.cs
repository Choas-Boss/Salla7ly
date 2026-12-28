using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Interfaces;
using FixItForMe.Business.Mappings;
using FixItForMe.Contracts.Technicians;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using Microsoft.EntityFrameworkCore;

public class TechnicianService(
    ICurrentUser me,
    IGenericRepository<TechnicianProfile> profiles,
    IGenericRepository<Category> cats,
    IGenericRepository<City> cities,
    IUnitOfWork uow
) : ITechnicianService
{
    public async Task<TechnicianProfileDto> GetMyProfileAsync(
        CancellationToken ct)
        => (await LoadAsync(me.RequiredUserId, ct)).ToDto();

    public async Task<TechnicianProfileDto> GetProfileAsync(
        long id,
        CancellationToken ct)
        => (await LoadAsync(id, ct)).ToDto();

    public async Task<TechnicianProfileDto> UpdateMyProfileAsync(
        UpdateTechnicianProfileDto dto,
        CancellationToken ct)
    {
        if (dto.YearsExperience is < 0 or > 70)
            throw new AppValidationException(
                "YearsExperience must be between 0 and 70.");

        if (dto.Bio?.Length > 2000)
            throw new AppValidationException("Bio is too long.");

        var p = await LoadAsync(me.RequiredUserId, ct);

        p.Bio = dto.Bio?.Trim();
        p.YearsExperience = dto.YearsExperience;
        p.AcceptsEmergencies = dto.AcceptsEmergencies;

        await uow.SaveChangesAsync(ct);

        return p.ToDto();
    }

    public async Task<TechnicianProfileDto> UpdateCoverageAsync(
        UpdateCoverageDto dto,
        CancellationToken ct = default)
    {
        if (dto.CategoryIds is null || dto.CityIds is null)
            throw new AppValidationException(
                "Categories and cities are required.");

        var catIds = dto.CategoryIds.Distinct().ToList();
        var cityIds = dto.CityIds.Distinct().ToList();

        // Categories are selected on the technician profile screen.
        // Cities are selected later, directly above the coverage map, so an
        // empty city list is valid while the technician is completing the profile.
        if (catIds.Count == 0)
            throw new AppValidationException(
                "Select at least one category.");

        if (await cats.Query().CountAsync(
                c => catIds.Contains(c.Id) && c.IsActive, ct)
            != catIds.Count)
        {
            throw new AppValidationException(
                "One or more categories are invalid.");
        }

        if (await cities.Query().CountAsync(
                c => cityIds.Contains(c.Id) && c.IsActive, ct)
            != cityIds.Count)
        {
            throw new AppValidationException(
                "One or more cities are invalid.");
        }

        bool hasLatitude = dto.CoverageLatitude.HasValue;
        bool hasLongitude = dto.CoverageLongitude.HasValue;
        bool hasRadius = dto.CoverageRadiusKm.HasValue;

        if (hasLatitude != hasLongitude || hasLatitude != hasRadius)
        {
            throw new AppValidationException(
                "Coverage latitude, longitude and radius must be provided together.");
        }

        if (hasLatitude)
        {
            double latitude = dto.CoverageLatitude!.Value;
            double longitude = dto.CoverageLongitude!.Value;
            int radius = dto.CoverageRadiusKm!.Value;

            if (!double.IsFinite(latitude) || latitude < -90 || latitude > 90)
            {
                throw new AppValidationException(
                    "Coverage latitude must be between -90 and 90.");
            }

            if (!double.IsFinite(longitude) || longitude < -180 || longitude > 180)
            {
                throw new AppValidationException(
                    "Coverage longitude must be between -180 and 180.");
            }

            if (radius < 2 || radius > 50)
            {
                throw new AppValidationException(
                    "Coverage radius must be between 2 and 50 kilometers.");
            }
        }

        var p = await LoadAsync(me.RequiredUserId, ct);

        p.Categories.Clear();
        foreach (long categoryId in catIds)
        {
            p.Categories.Add(new TechnicianCategory
            {
                TechnicianId = p.UserId,
                CategoryId = categoryId
            });
        }

        p.Cities.Clear();
        foreach (long cityId in cityIds)
        {
            p.Cities.Add(new TechnicianCity
            {
                TechnicianId = p.UserId,
                CityId = cityId
            });
        }

        // Older callers may update only category/city selections. In that case,
        // keep the existing map point and radius instead of clearing them.
        if (hasLatitude)
        {
            p.CoverageLatitude = dto.CoverageLatitude;
            p.CoverageLongitude = dto.CoverageLongitude;
            p.CoverageRadiusKm = dto.CoverageRadiusKm;
        }

        await uow.SaveChangesAsync(ct);

        return p.ToDto();
    }

    private async Task<TechnicianProfile> LoadAsync(
        long userId,
        CancellationToken ct)
        => await profiles.Query()
            .Include(p => p.User)
            .Include(p => p.Categories)
            .Include(p => p.Cities)
            .FirstOrDefaultAsync(p => p.UserId == userId, ct)
            ?? throw new NotFoundException(
                "Technician profile not found.");
}
