using FixItForMe.DataAccess.Entities;

namespace FixItForMe.DataAccess.Repositories;

public interface IRepairRequestRepository
{
    Task AddAsync(RepairRequest request, CancellationToken ct = default);

    Task<(IReadOnlyList<RepairRequest> Items, int Total)> GetMineAsync(
        long clientId,
        int page,
        int pageSize,
        CancellationToken ct = default);

    Task<RepairRequest?> GetDetailsAsync(
        long id,
        long clientId,
        CancellationToken ct = default);

    Task<RepairRequest?> GetForUpdateAsync(
    long id,
    long clientId,
    CancellationToken ct = default);

    Task<bool> CityExistsAsync(long cityId, CancellationToken ct = default);
    Task<bool> CategoryExistsAsync(long categoryId, CancellationToken ct = default);
    Task<bool> HazardTypeExistsAsync(long hazardTypeId, CancellationToken ct = default);


}