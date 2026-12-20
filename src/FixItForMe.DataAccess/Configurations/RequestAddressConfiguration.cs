using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class RequestAddressConfiguration : IEntityTypeConfiguration<RequestAddress>
{
    public void Configure(EntityTypeBuilder<RequestAddress> b)
    {
        b.Property(x => x.Street)
            .HasMaxLength(200)
            .IsRequired();
        b.Property(x => x.Details)
            .HasMaxLength(500);

        b.HasIndex(x => x.RequestId)
            .IsUnique();
    }
}