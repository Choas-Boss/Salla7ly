using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;


namespace FixItForMe.DataAccess.Seed;

public static class DbSeeder
{
    public static async Task SeedAsync(AppDbContext db, string adminPhone, string adminName, string adminPasswordHash)
    {
        if (!await db.Cities.AnyAsync())
        {
            db.Cities.AddRange(
                new City { NameEn = "Cairo", NameAr = "القاهرة" }, new City { NameEn = "Giza", NameAr = "الجيزة" },
                new City { NameEn = "Alexandria", NameAr = "الإسكندرية" });
        }

        if (!await db.Categories.AnyAsync())
        {
            db.Categories.AddRange(
                new Category { Slug = "plumbing", NameEn = "Plumbing", NameAr = "سباكة" },
                new Category { Slug = "electrical", NameEn = "Electrical", NameAr = "كهرباء", RequiresLicense = true },
                new Category { Slug = "carpentry", NameEn = "Carpentry", NameAr = "نجارة" });
        }

        if (!await db.Users.AnyAsync(u => u.Role == UserRole.Admin))
        {
            db.Users.Add(new User { Role = UserRole.Admin, PhoneE164 = adminPhone, FullName = adminName,
                PasswordHash = adminPasswordHash, PhoneVerifiedAt = DateTimeOffset.UtcNow });
        }
        
        await db.SaveChangesAsync();
    }
}