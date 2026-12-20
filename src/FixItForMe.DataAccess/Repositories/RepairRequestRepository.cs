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

    public async Task<(IReadOnlyList<RepairRequest> Items, int Total)> GetMineAsync(
        long clientId,
        int page,
        int pageSize,
        CancellationToken ct = default)
    {
        var query = _db.RepairRequests
            .Where(r => r.ClientId == clientId)
            .AsNoTracking();

        var total = await query.CountAsync(ct);

        var items = await query
            .Include(r => r.City)
            .Include(r => r.Category)
            .OrderByDescending(r => r.CreatedAt)
            .ThenByDescending(r => r.Id)
            .Skip((page - 1) * pageSize)
            .Take(pageSize)
            .ToListAsync(ct);

        return (items, total);
    }

    public Task<RepairRequest?> GetDetailsAsync(
    long id,
    long clientId,
    CancellationToken ct = default)
    {
        return _db.RepairRequests
            .Include(r => r.Address)
            .Include(r => r.StatusHistory)
            .AsNoTracking()
            .FirstOrDefaultAsync(
                r => r.Id == id && r.ClientId == clientId,
                ct);
    }

    public Task<RepairRequest?> GetForUpdateAsync(
    long id,
    long clientId,
    CancellationToken ct = default)
    {
        return _db.RepairRequests
            .Include(r => r.StatusHistory)
            .FirstOrDefaultAsync(
                r => r.Id == id && r.ClientId == clientId,
                ct);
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