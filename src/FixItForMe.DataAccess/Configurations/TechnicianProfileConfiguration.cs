using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class TechnicianProfileConfiguration : IEntityTypeConfiguration<TechnicianProfile>
{
    public void Configure(EntityTypeBuilder<TechnicianProfile> b)
    {
        b.ToTable("TechnicianProfiles", t =>
        {
            t.HasCheckConstraint("CK_TP_Years", "[YearsExperience] IS NULL OR [YearsExperience] BETWEEN 0 AND 70");
            t.HasCheckConstraint("CK_TP_Verified", "[VerificationStatus] <> 'Verified' OR [VerifiedAt] IS NOT NULL");
        });
        b.HasKey(x => x.UserId);
        b.Property(x => x.VerificationStatus)
            .HasConversion<string>()
            .HasMaxLength(20);
        b.HasIndex(x => x.VerificationStatus);
        b.HasOne(x => x.VerifiedBy)
            .WithMany()
            .HasForeignKey(x => x.VerifiedById)
            .OnDelete(DeleteBehavior.Restrict);
    }
}
