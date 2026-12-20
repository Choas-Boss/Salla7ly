using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.DataAccess.Repositories;

public class RepairRequestRepository : IRepairRequestRepository
{
    private readonly AppDbContext _db;

    public RepairRequestRepository(AppDbContext db)
    {
        _db = db;
    }

    public async Task AddAsync(RepairRequest request, CancellationToken ct = default)
    {
        await _db.RepairRequests.AddAsync(request, ct);
    }

    public Task<RepairRequest?> GetByIdWithDetailsAsync(
        long id,
        CancellationToken ct = default)
    {
        return _db.RepairRequests
            .Include(r => r.Address)
            .AsNoTracking()
            .FirstOrDefaultAsync(r => r.Id == id, ct);
    }

    public Task<bool> CityExistsAsync(long cityId, CancellationToken ct = default)
    {
        return _db.Cities.AnyAsync(c => c.Id == cityId, ct);
    }

    public Task<bool> CategoryExistsAsync(long categoryId, CancellationToken ct = default)
    {
        return _db.Categories.AnyAsync(c => c.Id == categoryId, ct);
    }

    public Task<bool> HazardTypeExistsAsync(long hazardTypeId, CancellationToken ct = default)
    {
        return _db.HazardTypes.AnyAsync(h => h.Id == hazardTypeId, ct);
    }
}