using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class RequestStatusHistoryConfiguration : IEntityTypeConfiguration<RequestStatusHistory>
{
    public void Configure(EntityTypeBuilder<RequestStatusHistory> b)
    {
        b.Property(x => x.FromStatus)
            .HasConversion<string>()
            .HasMaxLength(20);
        b.Property(x => x.ToStatus)
            .HasConversion<string>()
            .HasMaxLength(20);

        b.HasIndex(x => x.RequestId);

        b.HasOne(x => x.Request)
        .WithMany(r => r.StatusHistory)
         .HasForeignKey(x => x.RequestId)
        .OnDelete(DeleteBehavior.Cascade);
        b.HasOne(x => x.ChangedByUser)
            .WithMany()
            .HasForeignKey(x => x.ChangedByUserId)
            .OnDelete(DeleteBehavior.Restrict);
    }
}