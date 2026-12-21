using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class JobPartConfiguration : IEntityTypeConfiguration<JobPart>
{
    public void Configure(EntityTypeBuilder<JobPart> b)
    {
        b.Property(x => x.Name)
            .HasMaxLength(150)
            .IsRequired();
        b.Property(x => x.UnitPrice)
            .HasPrecision(18, 2);
        b.Property(x => x.Status)
            .HasConversion<string>()
            .HasMaxLength(20);

        b.HasIndex(x => x.RequestId);

        b.HasOne(x => x.Request)
            .WithMany()
            .HasForeignKey(x => x.RequestId)
            .OnDelete(DeleteBehavior.Cascade);
    }
}