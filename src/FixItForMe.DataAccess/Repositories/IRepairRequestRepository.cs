using FixItForMe.DataAccess.Entities;

namespace FixItForMe.DataAccess.Repositories;

public interface IRepairRequestRepository
{
    Task AddAsync(RepairRequest request, CancellationToken ct = default);

    Task<RepairRequest?> GetByIdWithDetailsAsync(
        long id,
        CancellationToken ct = default);

    Task<bool> CityExistsAsync(long cityId, CancellationToken ct = default);

    Task<bool> CategoryExistsAsync(long categoryId, CancellationToken ct = default);

    Task<bool> HazardTypeExistsAsync(long hazardTypeId, CancellationToken ct = default);
}