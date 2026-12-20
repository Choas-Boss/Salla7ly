using FixItForMe.Contracts.Catalog;

public interface ICatalogService
{
    Task<IReadOnlyList<CategoryDto>> GetCategoriesAsync();
    Task<IReadOnlyList<ServiceDto>> GetServicesByCategoryAsync(long categoryId);
    Task<ServiceDto> GetServiceByIdAsync(int id);
}