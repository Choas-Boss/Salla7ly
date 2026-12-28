
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.DataAccess.Seed;

public static class DbSeeder
{
    private sealed record CitySeed(
        string NameEn,
        string NameAr,
        double Latitude,
        double Longitude
    );

    private static readonly CitySeed[] EgyptianGovernorates =
    {
        new("Cairo", "القاهرة", 30.0444, 31.2357),
        new("Giza", "الجيزة", 29.9870, 31.2118),
        new("Alexandria", "الإسكندرية", 31.2001, 29.9187),

        new("Aswan", "أسوان", 23.606, 32.264),
        new("Assiut", "أسيوط", 27.359, 31.795),
        new("Behera", "البحيرة", 30.689, 30.356),
        new("Beni Suef", "بني سويف", 28.725, 31.338),
        new("Dakahlia", "الدقهلية", 30.966, 31.469),
        new("Damietta", "دمياط", 31.394, 31.628),
        new("Fayoum", "الفيوم", 29.318, 30.585),
        new("Gharbia", "الغربية", 30.872, 31.017),
        new("Ismailia", "الإسماعيلية", 30.603, 32.550),
        new("Kafr El-Shikh", "كفر الشيخ", 31.310, 30.901),
        new("Kalyoubia", "القليوبية", 30.360, 31.209),
        new("Luxor", "الأقصر", 25.658, 32.725),
        new("Matrouh", "مطروح", 29.667, 27.403),
        new("Menia", "المنيا", 28.156, 31.610),
        new("Menoufia", "المنوفية", 30.358, 30.661),
        new("New Valley", "الوادي الجديد", 24.719, 28.709),
        new("North Sinai", "شمال سيناء", 30.425, 33.701),
        new("Port Said", "بورسعيد", 31.067, 32.430),
        new("Qena", "قنا", 25.963, 33.154),
        new("Red Sea", "البحر الأحمر", 25.588, 33.944),
        new("Sharkia", "الشرقية", 30.650, 31.772),
        new("South Sinai", "جنوب سيناء", 28.836, 33.902),
        new("Suez", "السويس", 29.622, 32.121),
        new("Suhag", "سوهاج", 26.726, 32.175)
    };

    public static async Task SeedAsync(
        AppDbContext db,
        string adminPhone,
        string adminName,
        string adminPasswordHash)
    {
        // Always synchronize the governorates.
        // Existing records are updated instead of duplicated.
        await SeedCitiesAsync(db);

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
            db.HazardTypes.Add(
                new HazardType { Name = "Gas leak" }
            );

            await db.SaveChangesAsync();

            db.HazardTypes.Add(
                new HazardType { Name = "Electrical danger" }
            );

            await db.SaveChangesAsync();

            db.HazardTypes.Add(
                new HazardType { Name = "Water leak" }
            );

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

    private static async Task SeedCitiesAsync(AppDbContext db)
    {
        var existingCities = await db.Cities.ToListAsync();

        foreach (var seed in EgyptianGovernorates)
        {
            var existingCity = existingCities.FirstOrDefault(city =>
                string.Equals(
                    city.NameEn,
                    seed.NameEn,
                    StringComparison.OrdinalIgnoreCase
                )
                ||
                string.Equals(
                    city.NameAr,
                    seed.NameAr,
                    StringComparison.OrdinalIgnoreCase
                )
            );

            if (existingCity != null)
            {
                // Update the existing record without changing its ID.
                existingCity.NameEn = seed.NameEn;
                existingCity.NameAr = seed.NameAr;
                existingCity.Latitude = seed.Latitude;
                existingCity.Longitude = seed.Longitude;
                existingCity.IsActive = true;
            }
            else
            {
                // Add only governorates that do not already exist.
                var newCity = new City
                {
                    NameEn = seed.NameEn,
                    NameAr = seed.NameAr,
                    Latitude = seed.Latitude,
                    Longitude = seed.Longitude,
                    IsActive = true
                };

                db.Cities.Add(newCity);
                existingCities.Add(newCity);
            }
        }

        await db.SaveChangesAsync();
    }
}
