using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class VerificationDocumentConfiguration : IEntityTypeConfiguration<VerificationDocument>
{
    public void Configure(EntityTypeBuilder<VerificationDocument> b)
    {
        b.ToTable("VerificationDocuments", t =>
        {
            t.HasCheckConstraint("CK_VD_Review",
                "([Status] = 'Pending' AND [ReviewedById] IS NULL AND [ReviewedAt] IS NULL) OR " +
                "([Status] <> 'Pending' AND [ReviewedById] IS NOT NULL AND [ReviewedAt] IS NOT NULL)");
            t.HasCheckConstraint("CK_VD_Reject",
                "[Status] <> 'Rejected' OR LEN(LTRIM(RTRIM(ISNULL([RejectionReason], '')))) > 0");
        });
        b.Property(x => x.DocType)
            .HasConversion<string>()
            .HasMaxLength(30);
        b.Property(x => x.Status)
            .HasConversion<string>()
            .HasMaxLength(20);
        b.Property(x => x.StorageKey)
            .HasMaxLength(300)
            .IsRequired();
        b.HasIndex(x => new { x.TechnicianId, x.DocType, x.Status });
        b.HasIndex(x => x.SubmittedAt).HasFilter("[Status] = 'Pending'");
        b.HasOne(x => x.Technician)
            .WithMany(p => p.Documents)
            .HasForeignKey(x => x.TechnicianId)
            .OnDelete(DeleteBehavior.Cascade);
        b.HasOne<Category>()
            .WithMany()
            .HasForeignKey(x => x.CategoryId)
            .OnDelete(DeleteBehavior.Restrict);
        b.HasOne<User>()
            .WithMany()
            .HasForeignKey(x => x.ReviewedById)
            .OnDelete(DeleteBehavior.Restrict);
    }
}