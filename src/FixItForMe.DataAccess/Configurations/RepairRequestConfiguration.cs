using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class RepairRequestConfiguration : IEntityTypeConfiguration<RepairRequest>
{
    public void Configure(EntityTypeBuilder<RepairRequest> b)
    {
        b.Property(x => x.Title)
            .HasMaxLength(150)
            .IsRequired();
        b.Property(x => x.Description)
            .HasMaxLength(2000)
            .IsRequired();
        b.Property(x => x.Status)
            .HasConversion<string>()
            .HasMaxLength(20);

        b.Property(x => x.RowVersion)
            .IsRowVersion();

    
        b.HasIndex(x => new { x.Status, x.CityId, x.CategoryId });

        b.HasOne(x => x.Client)
            .WithMany()
            .HasForeignKey(x => x.ClientId)
            .OnDelete(DeleteBehavior.Restrict);
        b.HasOne(x => x.AssignedTechnician)
            .WithMany()
            .HasForeignKey(x => x.AssignedTechnicianId)
            .OnDelete(DeleteBehavior.Restrict);
        b.HasOne(x => x.Category)
            .WithMany()
            .HasForeignKey(x => x.CategoryId)
            .OnDelete(DeleteBehavior.Restrict);
        b.HasOne(x => x.City)
            .WithMany()
            .HasForeignKey(x => x.CityId)
            .OnDelete(DeleteBehavior.Restrict);
        b.HasOne(x => x.Service)
            .WithMany()
            .HasForeignKey(x => x.ServiceId)
            .OnDelete(DeleteBehavior.Restrict);

        
        b.HasOne(x => x.Address)
            .WithOne(a => a.Request)
            .HasForeignKey<RequestAddress>(a => a.RequestId)
            .OnDelete(DeleteBehavior.Cascade);
    }
}