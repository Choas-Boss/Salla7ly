using FixItForMe.Contracts.Catalog;

namespace FixItForMe.Business.Services.Catalog;

public interface ICatalogService
{
    Task<IReadOnlyList<CategoryDto>> GetCategoriesAsync();

    Task<IReadOnlyList<ServiceDto>> GetServicesByCategoryAsync(int categoryId);

    Task<ServiceDto> GetServiceByIdAsync(int id);
}