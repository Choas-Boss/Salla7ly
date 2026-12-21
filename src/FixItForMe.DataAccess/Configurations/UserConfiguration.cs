using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

public class UserConfiguration : IEntityTypeConfiguration<User>
{
    public void Configure(EntityTypeBuilder<User> b)
    {
        b.ToTable("Users", t => t.HasCheckConstraint("CK_Users_Phone",
            "[PhoneE164] LIKE '+201[0125][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]'"));
        b.Property(x => x.PhoneE164)
            .HasMaxLength(13)
            .IsRequired();
        b.Property(x => x.FullName)
            .HasMaxLength(100)
            .IsRequired();
        b.Property(x => x.Email)
            .HasMaxLength(254);
        b.Property(x => x.PasswordHash)
            .HasMaxLength(100)
            .IsRequired();
        b.Property(x => x.Role)
            .HasConversion<string>()
            .HasMaxLength(20);
        b.Property(x => x.Status)
            .HasConversion<string>()
            .HasMaxLength(20);
        b.HasIndex(x => x.PhoneE164)
            .IsUnique();
        b.HasIndex(x => x.Email)
            .IsUnique()
            .HasFilter("[Email] IS NOT NULL");
        b.HasOne(x => x.TechnicianProfile)
            .WithOne(p => p.User)
            .HasForeignKey<TechnicianProfile>(p => p.UserId)
            .OnDelete(DeleteBehavior.Cascade);
    }
}
