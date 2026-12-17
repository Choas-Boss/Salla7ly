using Microsoft.EntityFrameworkCore;
using Salla7ly.Offers.Models;
using System.Reflection.Emit;

namespace Salla7ly.Offers.Data;

public class OfferDbContext : DbContext
{
    public OfferDbContext(DbContextOptions<OfferDbContext> options)
        : base(options) { }

    public DbSet<Offer> Offers => Set<Offer>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<Offer>().ToTable("offers");
    }
}