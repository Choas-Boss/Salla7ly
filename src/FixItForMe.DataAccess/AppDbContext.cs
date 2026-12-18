using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.DataAccess;

public class AppDbContext(DbContextOptions<AppDbContext> options)
    : DbContext(options)
{
    public DbSet<Category> Categories => Set<Category>();

    public DbSet<Service> Services => Set<Service>();

    protected override void OnModelCreating(ModelBuilder b)
    {
        base.OnModelCreating(b);

        b.Entity<Category>()
            .Property(x => x.Name)
            .HasMaxLength(100)
            .IsRequired();

        b.Entity<Service>()
            .Property(x => x.Name)
            .HasMaxLength(150)
            .IsRequired();

        b.Entity<Service>()
            .Property(x => x.StartingPrice)
            .HasPrecision(10, 2);

        b.Entity<Service>()
            .Property(x => x.EmergencyFee)
            .HasPrecision(10, 2);

        b.Entity<Category>().HasData(
            new Category { Id = 1, Name = "Plumbing" },
            new Category { Id = 2, Name = "Electrical" },
            new Category { Id = 3, Name = "Air Conditioning" }
        );

        b.Entity<Service>().HasData(
            new Service
            {
                Id = 1,
                CategoryId = 1,
                Name = "Leak repair",
                StartingPrice = 150,
                IsEmergency = true,
                EmergencyFee = 100,
                EstimatedArrivalMinutes = 45
            },
            new Service
            {
                Id = 2,
                CategoryId = 1,
                Name = "Drain unclogging",
                StartingPrice = 120
            },
            new Service
            {
                Id = 3,
                CategoryId = 2,
                Name = "Power outage fix",
                StartingPrice = 200,
                IsEmergency = true,
                EmergencyFee = 150,
                EstimatedArrivalMinutes = 30
            },
            new Service
            {
                Id = 4,
                CategoryId = 3,
                Name = "AC maintenance",
                StartingPrice = 300
            }
        );

    }
}
