using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class CategoryConfiguration : IEntityTypeConfiguration<Category>
{
    public void Configure(EntityTypeBuilder<Category> b)
    {
        b.HasIndex(x => x.Slug)
            .IsUnique();
        b.Property(x => x.Slug)
            .HasMaxLength(50);
        b.Property(x => x.NameEn)
            .HasMaxLength(100);
        b.Property(x => x.NameAr)
            .HasMaxLength(100);
    }
}
