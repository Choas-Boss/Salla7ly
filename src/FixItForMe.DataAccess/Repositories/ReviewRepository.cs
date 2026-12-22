using FixItForMe.Contracts.Common;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.DataAccess.Repositories;

public class ReviewRepository : IReviewRepository
{
    private readonly AppDbContext _db;

    public ReviewRepository(AppDbContext db)
    {
        _db = db;
    }

    public Task<RepairRequest?> GetCompletedRequestAsync(
        long requestId,
        long clientId,
        CancellationToken ct = default)
    {
        return _db.RepairRequests.FirstOrDefaultAsync(
            r => r.Id == requestId &&
                 r.ClientId == clientId &&
                 r.Status == RequestStatus.Completed &&
                 r.AssignedTechnicianId != null,
            ct);
    }

    public async Task AddAsync(
        Review review,
        CancellationToken ct = default)
    {
        await _db.Reviews.AddAsync(review, ct);
    }

    public Task<bool> ExistsForRequestAsync(
        long requestId,
        CancellationToken ct = default)
    {
        return _db.Reviews.AnyAsync(
            r => r.RequestId == requestId,
            ct);
    }

    public async Task<(IReadOnlyList<Review> Items, int Total)> GetTechnicianReviewsAsync(
        long technicianId,
        int page,
        int pageSize,
        CancellationToken ct = default)
    {
        var query = _db.Reviews
            .AsNoTracking()
            .Where(r => r.TechnicianId == technicianId && !r.IsHidden);

        var total = await query.CountAsync(ct);

        var items = await query
            .OrderByDescending(r => r.CreatedAt)
            .ThenByDescending(r => r.Id)
            .Skip((page - 1) * pageSize)
            .Take(pageSize)
            .ToListAsync(ct);

        return (items, total);
    }
}