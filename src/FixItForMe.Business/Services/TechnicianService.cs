using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Mappings;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using Microsoft.EntityFrameworkCore;

public class TechnicianService(ICurrentUser me, IGenericRepository<TechnicianProfile> profiles, IGenericRepository<Category> cats, IGenericRepository<City> cities, IUnitOfWork uow) : ITechnicianService
{
    public async Task<TechnicianProfileDto> GetMyProfileAsync(CancellationToken ct)
        => (await LoadAsync(me.RequiredUserId, ct)).ToDto();

    public async Task<TechnicianProfileDto> GetProfileAsync(long id, CancellationToken ct)
        => (await LoadAsync(id, ct)).ToDto();

    public async Task<TechnicianProfileDto> UpdateMyProfileAsync(UpdateTechnicianProfileDto dto, CancellationToken ct)
    {
        if (dto.YearsExperience is < 0 or > 70)
            throw new AppValidationException("YearsExperience must be between 0 and 70.");

        if (dto.Bio?.Length > 2000)
            throw new AppValidationException("Bio is too long.");

        var p = await LoadAsync(me.RequiredUserId, ct);

        p.Bio = dto.Bio?.Trim();
        p.YearsExperience = dto.YearsExperience;
        p.AcceptsEmergencies = dto.AcceptsEmergencies;

        await uow.SaveChangesAsync(ct);

        return p.ToDto();
    }

    public async Task<TechnicianProfileDto> UpdateCoverageAsync(UpdateCoverageDto dto, CancellationToken ct)
    {
        var catIds = dto.CategoryIds.Distinct().ToList();
        var cityIds = dto.CityIds.Distinct().ToList();

        if (catIds.Count == 0 || cityIds.Count == 0)
            throw new AppValidationException("Select at least one category and one city.");

        if (await cats.Query().CountAsync(c => catIds.Contains(c.Id) && c.IsActive, ct) != catIds.Count)
            throw new AppValidationException("One or more categories are invalid.");

        if (await cities.Query().CountAsync(c => cityIds.Contains(c.Id) && c.IsActive, ct) != cityIds.Count)
            throw new AppValidationException("One or more cities are invalid.");

        var p = await LoadAsync(me.RequiredUserId, ct);
        foreach (var x in p.Categories.Where(x => !catIds.Contains(x.CategoryId)).ToList())
            p.Categories.Remove(x);

        foreach (var id in catIds.Except(p.Categories.Select(x => x.CategoryId)).ToList())
            p.Categories.Add(new TechnicianCategory { TechnicianId = p.UserId, CategoryId = id });

        foreach (var x in p.Cities.Where(x => !cityIds.Contains(x.CityId)).ToList())
            p.Cities.Remove(x);

        foreach (var id in cityIds.Except(p.Cities.Select(x => x.CityId)).ToList())
            p.Cities.Add(new TechnicianCity { TechnicianId = p.UserId, CityId = id });

        await uow.SaveChangesAsync(ct);

        return p.ToDto();
    }

    private async Task<TechnicianProfile> LoadAsync(long userId, CancellationToken ct)
        => await profiles.Query()
            .Include(p => p.User)
            .Include(p => p.Categories)
            .Include(p => p.Cities)
            .FirstOrDefaultAsync(p => p.UserId == userId, ct)
                ?? throw new NotFoundException("Technician profile not found.");
}
