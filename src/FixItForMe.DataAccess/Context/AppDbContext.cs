using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using FixItForMe.DataAccess.Views;

namespace FixItForMe.DataAccess.Context;

public class AppDbContext(DbContextOptions<AppDbContext> options) : DbContext(options)
{
    public DbSet<User> Users => Set<User>();
    public DbSet<RefreshToken> RefreshTokens => Set<RefreshToken>();
    public DbSet<PhoneVerification> PhoneVerifications => Set<PhoneVerification>();
    public DbSet<City> Cities => Set<City>();
    public DbSet<Category> Categories => Set<Category>();
    public DbSet<Service> Services => Set<Service>();
    public DbSet<TechnicianProfile> TechnicianProfiles => Set<TechnicianProfile>();
    public DbSet<TechnicianCategory> TechnicianCategories => Set<TechnicianCategory>();
    public DbSet<TechnicianCity> TechnicianCities => Set<TechnicianCity>();
    public DbSet<VerificationDocument> VerificationDocuments => Set<VerificationDocument>();

    public DbSet<RepairRequest> RepairRequests => Set<RepairRequest>();
    public DbSet<RequestAddress> RequestAddresses => Set<RequestAddress>();
    public DbSet<RequestStatusHistory> RequestStatusHistories => Set<RequestStatusHistory>();
    public DbSet<HazardType> HazardTypes => Set<HazardType>();

    public DbSet<Offer> Offers => Set<Offer>();
    public DbSet<JobPart> JobParts => Set<JobPart>();
    public DbSet<Review> Reviews => Set<Review>();
    public DbSet<Notification> Notifications => Set<Notification>();
    public DbSet<AssignedJobAddressView> AssignedJobAddresses => Set<AssignedJobAddressView>();

    protected override void OnModelCreating(ModelBuilder mb) =>
        mb.ApplyConfigurationsFromAssembly(typeof(AppDbContext).Assembly);

    public override Task<int> SaveChangesAsync(CancellationToken ct = default)
    {
        var now = DateTimeOffset.UtcNow;

        foreach (var e in ChangeTracker.Entries().Where(e => e.State == EntityState.Modified))
        {
            if (e.Entity is User u) u.UpdatedAt = now;
            else if (e.Entity is TechnicianProfile p) p.UpdatedAt = now;
            else if (e.Entity is RepairRequest r) r.UpdatedAt = now;
        }

        return base.SaveChangesAsync(ct);
    }
}
