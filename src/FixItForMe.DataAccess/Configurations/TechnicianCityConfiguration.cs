using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class TechnicianCityConfiguration : IEntityTypeConfiguration<TechnicianCity>
{
    public void Configure(EntityTypeBuilder<TechnicianCity> b)
    {
        b.HasKey(x => new { x.TechnicianId, x.CityId });
        b.HasIndex(x => new { x.CityId, x.TechnicianId });
        b.HasOne<TechnicianProfile>()
            .WithMany(p => p.Cities)
            .HasForeignKey(x => x.TechnicianId)
            .OnDelete(DeleteBehavior.Cascade);
        b.HasOne<City>()
            .WithMany()
            .HasForeignKey(x => x.CityId)
            .OnDelete(DeleteBehavior.Restrict);
    }
}
