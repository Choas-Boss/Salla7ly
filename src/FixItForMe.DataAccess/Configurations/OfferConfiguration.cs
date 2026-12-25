using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class OfferConfiguration : IEntityTypeConfiguration<Offer>
{
    public void Configure(EntityTypeBuilder<Offer> b)
    {
        b.Property(x => x.Price)
            .HasPrecision(18, 2);
        b.Property(x => x.Note)
            .HasMaxLength(500);
        b.Property(x => x.Status)
            .HasConversion<string>()
            .HasMaxLength(20);

        b.Property(x => x.RowVersion)
            .IsRowVersion();

        
        b.HasIndex(x => new { x.RequestId, x.TechnicianId })
            .IsUnique()
            .HasFilter("[Status] <> 'Withdrawn'");

        b.HasOne(x => x.Request)
            .WithMany()
            .HasForeignKey(x => x.RequestId)
            .OnDelete(DeleteBehavior.Cascade);
        b.HasOne(x => x.Technician)
            .WithMany()
            .HasForeignKey(x => x.TechnicianId)
            .OnDelete(DeleteBehavior.Restrict);
    }
}