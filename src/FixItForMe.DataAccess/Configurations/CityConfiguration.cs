using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class CityConfiguration : IEntityTypeConfiguration<City>
{
    public void Configure(EntityTypeBuilder<City> b)
    {
        b.HasIndex(x => x.NameEn)
            .IsUnique();
        b.Property(x => x.NameEn)
            .HasMaxLength(100);
        b.Property(x => x.NameAr)
            .HasMaxLength(100);
    }
}
