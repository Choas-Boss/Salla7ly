using Microsoft.EntityFrameworkCore;
using Salla7ly.Offers.Models;

namespace Salla7ly.Offers.Data;

public class OfferDbContext : DbContext
{
    public OfferDbContext(DbContextOptions<OfferDbContext> options)
        : base(options) { }

    public DbSet<Offer> Offers => Set<Offer>();
    public DbSet<Notification> Notifications => Set<Notification>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<Offer>(entity =>
        {
            entity.ToTable("offers");
            entity.Property(o => o.RequestId).HasColumnName("request_id");
            entity.Property(o => o.TechnicianId).HasColumnName("technician_id");
            entity.Property(o => o.BasePrice).HasColumnName("base_price");
            entity.Property(o => o.PromisedArrivalAt).HasColumnName("promised_arrival_at");
            entity.Property(o => o.Note).HasColumnName("note");
            entity.Property(o => o.Status).HasColumnName("status");
            entity.Property(o => o.AcceptedAt).HasColumnName("accepted_at");
            entity.Property(o => o.WithdrawnAt).HasColumnName("withdrawn_at");
            entity.Property(o => o.CreatedAt).HasColumnName("created_at");
            entity.Property(o => o.UpdatedAt).HasColumnName("updated_at");
            entity.Property(o => o.RowVersion).HasColumnName("row_version");
        });

        modelBuilder.Entity<Notification>(entity =>
        {
            entity.ToTable("notifications");
            entity.Property(n => n.UserId).HasColumnName("user_id");
            entity.Property(n => n.RequestId).HasColumnName("request_id");
            entity.Property(n => n.OfferId).HasColumnName("offer_id");
            entity.Property(n => n.IsEmergency).HasColumnName("is_emergency");
            entity.Property(n => n.ReadAt).HasColumnName("read_at");
            entity.Property(n => n.CreatedAt).HasColumnName("created_at");
        });
    }
}