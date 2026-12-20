using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace FixItForMe.DataAccess.Configurations;

public class RepairRequestConfiguration : IEntityTypeConfiguration<RepairRequest>
{
    public void Configure(EntityTypeBuilder<RepairRequest> b)
    {
        b.HasKey(x => x.Id);
        b.Property(x => x.Description).IsRequired().HasMaxLength(2000);
        b.Property(x => x.Status).HasConversion<string>().HasMaxLength(30);
        b.Property(x => x.RowVersion).IsRowVersion();

        b.HasOne(x => x.Client).WithMany().HasForeignKey(x => x.ClientId).OnDelete(DeleteBehavior.Restrict);
        b.HasOne(x => x.City).WithMany().HasForeignKey(x => x.CityId).OnDelete(DeleteBehavior.Restrict);
        b.HasOne(x => x.Category).WithMany().HasForeignKey(x => x.CategoryId).OnDelete(DeleteBehavior.Restrict);
        b.HasOne(x => x.HazardType).WithMany().HasForeignKey(x => x.HazardTypeId).OnDelete(DeleteBehavior.Restrict);

        b.HasOne(x => x.Address).WithOne(a => a.RepairRequest)
            .HasForeignKey<RequestAddress>(a => a.RepairRequestId)
            .OnDelete(DeleteBehavior.Cascade);

        
        b.HasIndex(x => new { x.Status, x.CityId, x.CategoryId });
        b.HasIndex(x => x.ClientId);
    }
}

public class RequestAddressConfiguration : IEntityTypeConfiguration<RequestAddress>
{
    public void Configure(EntityTypeBuilder<RequestAddress> b)
    {
        b.HasKey(x => x.Id);
        b.Property(x => x.Street).IsRequired().HasMaxLength(200);
        b.Property(x => x.Building).IsRequired().HasMaxLength(100);
        b.Property(x => x.Floor).HasMaxLength(50);
        b.Property(x => x.Notes).HasMaxLength(500);
        b.HasIndex(x => x.RepairRequestId).IsUnique();
    }
}

public class RequestStatusHistoryConfiguration : IEntityTypeConfiguration<RequestStatusHistory>
{
    public void Configure(EntityTypeBuilder<RequestStatusHistory> b)
    {
        b.HasKey(x => x.Id);
        b.Property(x => x.FromStatus).HasConversion<string>().HasMaxLength(30);
        b.Property(x => x.ToStatus).HasConversion<string>().HasMaxLength(30);
        b.Property(x => x.Reason).HasMaxLength(500);
        b.HasOne(x => x.RepairRequest).WithMany(r => r.StatusHistory)
            .HasForeignKey(x => x.RepairRequestId).OnDelete(DeleteBehavior.Cascade);
    }
}

public class HazardTypeConfiguration : IEntityTypeConfiguration<HazardType>
{
    public void Configure(EntityTypeBuilder<HazardType> b)
    {
        b.HasKey(x => x.Id);
        b.Property(x => x.Name).IsRequired().HasMaxLength(100);
    }
}