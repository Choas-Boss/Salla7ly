using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class PhoneVerificationConfiguration : IEntityTypeConfiguration<PhoneVerification>
{
    public void Configure(EntityTypeBuilder<PhoneVerification> b)
    {
        b.ToTable("PhoneVerifications", t => t.HasCheckConstraint("CK_PV_Attempts", "[Attempts] BETWEEN 0 AND 10"));
        b.Property(x => x.PhoneE164)
            .HasMaxLength(13)
            .IsRequired();
        b.Property(x => x.CodeHash)
            .HasMaxLength(64)
            .IsRequired();
        b.Property(x => x.Purpose)
            .HasConversion<string>()
            .HasMaxLength(20);
        b.HasIndex(x => new { x.PhoneE164, x.CreatedAt });
    }
}
