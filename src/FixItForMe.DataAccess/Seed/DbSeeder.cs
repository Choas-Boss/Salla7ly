
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.DataAccess.Seed;

public static class DbSeeder
{
    public static async Task SeedAsync(
        AppDbContext db,
        string adminPhone,
        string adminName,
        string adminPasswordHash)
    {
        if (!await db.Cities.AnyAsync())
        {
            db.Cities.AddRange(
                new City { NameEn = "Cairo", NameAr = "القاهرة" },
                new City { NameEn = "Giza", NameAr = "الجيزة" },
                new City { NameEn = "Alexandria", NameAr = "الإسكندرية" }
            );
        }

        if (!await db.Categories.AnyAsync())
        {
            db.Categories.AddRange(
                new Category
                {
                    Slug = "plumbing",
                    NameEn = "Plumbing",
                    NameAr = "سباكة"
                },
                new Category
                {
                    Slug = "electrical",
                    NameEn = "Electrical",
                    NameAr = "كهرباء",
                    RequiresLicense = true
                },
                new Category
                {
                    Slug = "carpentry",
                    NameEn = "Carpentry",
                    NameAr = "نجارة"
                }
            );

            await db.SaveChangesAsync();
        }

        if (!await db.Services.AnyAsync())
        {
            var categories = await db.Categories
                .ToDictionaryAsync(c => c.Slug, c => c.Id);

            db.Services.AddRange(
                new Service
                {
                    CategoryId = categories["plumbing"],
                    Name = "Leak Repair",
                    Description = "Repair water leaks",
                    StartingPrice = 150,
                    IsEmergency = true,
                    EmergencyFee = 100,
                    EstimatedArrivalMinutes = 45
                },
                new Service
                {
                    CategoryId = categories["plumbing"],
                    Name = "Pipe Installation",
                    Description = "Install or replace water pipes",
                    StartingPrice = 250
                },
                new Service
                {
                    CategoryId = categories["electrical"],
                    Name = "Power Outage Fix",
                    Description = "Diagnose and fix electrical outages",
                    StartingPrice = 200,
                    IsEmergency = true,
                    EmergencyFee = 150,
                    EstimatedArrivalMinutes = 30
                },
                new Service
                {
                    CategoryId = categories["electrical"],
                    Name = "Electrical Wiring",
                    Description = "Install or repair electrical wiring",
                    StartingPrice = 300
                },
                new Service
                {
                    CategoryId = categories["carpentry"],
                    Name = "Furniture Repair",
                    Description = "Repair damaged furniture",
                    StartingPrice = 200
                }
            );
        }

        if (!await db.HazardTypes.AnyAsync())
        {
            db.HazardTypes.Add(new HazardType { Name = "Gas leak" });
            await db.SaveChangesAsync();
            db.HazardTypes.Add(new HazardType { Name = "Electrical danger" });
            await db.SaveChangesAsync();
            db.HazardTypes.Add(new HazardType { Name = "Water leak" });
            await db.SaveChangesAsync();
        }

        if (!await db.Users.AnyAsync(u => u.Role == UserRole.Admin))
        {
            db.Users.Add(new User
            {
                Role = UserRole.Admin,
                PhoneE164 = adminPhone,
                FullName = adminName,
                PasswordHash = adminPasswordHash,
                PhoneVerifiedAt = DateTimeOffset.UtcNow
            });
        }

        await db.SaveChangesAsync();
    }
}
