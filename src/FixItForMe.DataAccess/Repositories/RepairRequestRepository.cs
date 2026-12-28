using Contracts.Requests;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.DataAccess.Repositories;

public class RepairRequestRepository : IRepairRequestRepository
{
    private const double EarthRadiusKm = 6371.0088;

    private readonly AppDbContext _db;

    public RepairRequestRepository(AppDbContext db)
    {
        _db = db;
    }

    public async Task AddAsync(
        RepairRequest request,
        CancellationToken ct = default)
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

    public Task<bool> CityExistsAsync(
        long cityId,
        CancellationToken ct = default)
    {
        return _db.Cities.AnyAsync(c => c.Id == cityId, ct);
    }

    public Task<bool> CategoryExistsAsync(
        long categoryId,
        CancellationToken ct = default)
    {
        return _db.Categories.AnyAsync(c => c.Id == categoryId, ct);
    }

    public Task<bool> HazardTypeExistsAsync(
        long hazardTypeId,
        CancellationToken ct = default)
    {
        return _db.HazardTypes.AnyAsync(h => h.Id == hazardTypeId, ct);
    }

    public async Task<(IReadOnlyList<OpenRequestFeedItemDto> Items, int Total)> GetOpenFeedAsync(
        long technicianId,
        OpenFeedFilterDto filter,
        CancellationToken ct = default)
    {
        var coverage = await _db.TechnicianProfiles
            .AsNoTracking()
            .Where(p => p.UserId == technicianId)
            .Select(p => new
            {
                p.CoverageLatitude,
                p.CoverageLongitude,
                p.CoverageRadiusKm,
                p.AcceptsEmergencies
            })
            .SingleOrDefaultAsync(ct);

        if (coverage is null)
            return (Array.Empty<OpenRequestFeedItemDto>(), 0);

        var hasGeographicCoverage =
            coverage.CoverageLatitude.HasValue &&
            coverage.CoverageLongitude.HasValue &&
            coverage.CoverageRadiusKm.HasValue;

        var query = _db.RepairRequests
            .AsNoTracking()
            .Where(r =>
                r.Status == RequestStatus.Pending &&
                _db.TechnicianCategories.Any(tc =>
                    tc.TechnicianId == technicianId &&
                    tc.CategoryId == r.CategoryId) &&
                (!r.IsEmergency || coverage.AcceptsEmergencies));

        if (hasGeographicCoverage)
        {
            var latitudeRadians =
                coverage.CoverageLatitude!.Value * Math.PI / 180.0;
            var longitudeRadians =
                coverage.CoverageLongitude!.Value * Math.PI / 180.0;
            var radiusKm = coverage.CoverageRadiusKm!.Value;

            // Haversine distance is calculated in SQL by EF Core's SQL Server provider.
            // Requests without coordinates are intentionally excluded from radius matching.
            query = query.Where(r =>
                r.Address != null &&
                r.Address.Latitude.HasValue &&
                r.Address.Longitude.HasValue &&
                2.0 * EarthRadiusKm * Math.Asin(
                    Math.Sqrt(
                        Math.Pow(
                            Math.Sin((
                                r.Address.Latitude.Value * Math.PI / 180.0 -
                                latitudeRadians) / 2.0),
                            2.0) +
                        Math.Cos(latitudeRadians) *
                        Math.Cos(r.Address.Latitude.Value * Math.PI / 180.0) *
                        Math.Pow(
                            Math.Sin((
                                r.Address.Longitude.Value * Math.PI / 180.0 -
                                longitudeRadians) / 2.0),
                            2.0)
                    )
                ) <= radiusKm);
        }
        else
        {
            // Existing technicians without a configured center keep the old city-based behavior.
            query = query.Where(r =>
                _db.TechnicianCities.Any(tc =>
                    tc.TechnicianId == technicianId &&
                    tc.CityId == r.CityId));
        }

        if (filter.CityId.HasValue)
            query = query.Where(r => r.CityId == filter.CityId.Value);

        if (filter.CategoryId.HasValue)
            query = query.Where(r => r.CategoryId == filter.CategoryId.Value);

        if (filter.EmergencyOnly)
            query = query.Where(r => r.IsEmergency);

        var total = await query.CountAsync(ct);

        var items = await query
            .OrderByDescending(r => r.IsEmergency)
            .ThenByDescending(r => r.CreatedAt)
            .ThenByDescending(r => r.Id)
            .Skip((filter.Page - 1) * filter.PageSize)
            .Take(filter.PageSize)
            .Select(r => new OpenRequestFeedItemDto
            {
                Id = r.Id,
                Title = r.Title,
                CityId = r.CityId,
                CityNameEn = r.City.NameEn,
                CategoryId = r.CategoryId,
                CategoryNameEn = r.Category.NameEn,
                Description = r.Description,
                IsEmergency = r.IsEmergency,
                CreatedAt = r.CreatedAt,
                Latitude = r.Address.Latitude,
                Longitude = r.Address.Longitude
            })
            .ToListAsync(ct);

        return (items, total);
    }

    public Task<bool> IsVerifiedTechnicianAsync(
        long technicianId,
        CancellationToken ct = default)
    {
        return _db.TechnicianProfiles.AnyAsync(
            p => p.UserId == technicianId &&
                 p.VerificationStatus == VerificationStatus.Verified,
            ct);
    }
}
