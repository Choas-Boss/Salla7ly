using FixItForMe.Business.Exceptions;
using FixItForMe.Contracts.Catalog;
using FixItForMe.DataAccess.Context;
using Microsoft.EntityFrameworkCore;

public class CatalogService(AppDbContext context) : ICatalogService
{
    public async Task<IReadOnlyList<CategoryDto>> GetCategoriesAsync()
    {
        return await context.Categories
            .AsNoTracking()
            .Where(c => c.IsActive)
            .Select(c => new CategoryDto(
                c.Id,
                c.Slug,
                c.NameEn,
                c.NameAr,
                c.RequiresLicense
            ))
            .ToListAsync();
    }

    public async Task<IReadOnlyList<ServiceDto>> GetServicesByCategoryAsync(long categoryId)
    {
        if (!await context.Categories.AnyAsync(c => c.Id == categoryId && c.IsActive))
            throw new NotFoundException("Category not found.");

        return await context.Services
            .AsNoTracking()
            .Where(s => s.CategoryId == categoryId)
            .Select(s => new ServiceDto(
                s.Id,
                s.CategoryId,
                s.Name,
                s.Description,
                s.StartingPrice
            ))
            .ToListAsync();
    }

    public async Task<ServiceDto> GetServiceByIdAsync(int id)
    {
        var service = await context.Services
            .AsNoTracking()
            .Where(s => s.Id == id)
            .Select(s => new ServiceDto(
                s.Id,
                s.CategoryId,
                s.Name,
                s.Description,
                s.StartingPrice
            ))
            .FirstOrDefaultAsync();

        return service ?? throw new NotFoundException("Service not found.");
    }
}