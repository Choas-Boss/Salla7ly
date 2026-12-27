using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Services;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.Contracts.Offers;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Xunit;

namespace FixItForMe.Tests.Services;

public class OfferServiceTests
{
    // The in-memory provider does not generate SQL Server rowversion values, so the token is made
    // optional and not value-generated for these tests. Concurrency is a database behaviour and is
    // not exercised here; OfferService still catches DbUpdateConcurrencyException in production.
    private sealed class TestDbContext(DbContextOptions<AppDbContext> options) : AppDbContext(options)
    {
        protected override void OnModelCreating(ModelBuilder mb)
        {
            base.OnModelCreating(mb);

            mb.Entity<Offer>().Property(o => o.RowVersion)
                .IsRequired(false).IsConcurrencyToken(false).ValueGeneratedNever();

            mb.Entity<RepairRequest>().Property(r => r.RowVersion)
                .IsRequired(false).IsConcurrencyToken(false).ValueGeneratedNever();
        }
    }

    private static AppDbContext NewDb() =>
        new TestDbContext(new DbContextOptionsBuilder<AppDbContext>()
            .UseInMemoryDatabase($"offers-{Guid.NewGuid()}")
            .Options);

    private static OfferService NewService(AppDbContext db) =>
        new(db, new NotificationService(db));

    private static async Task<(AppDbContext Db, long RequestId, long ClientId, Offer Mine, Offer Other)>
        SeedTwoOffersAsync()
    {
        var db = NewDb();

        db.Users.AddRange(
            new User { Id = 1, Role = UserRole.Client, FullName = "Client One", PhoneE164 = "+201000000001" },
            new User { Id = 2, Role = UserRole.Technician, FullName = "Tech A", PhoneE164 = "+201000000002" },
            new User { Id = 3, Role = UserRole.Technician, FullName = "Tech B", PhoneE164 = "+201000000003" },
            new User { Id = 4, Role = UserRole.Technician, FullName = "Tech C", PhoneE164 = "+201000000004" });

        db.RepairRequests.Add(new RepairRequest
        {
            Id = 10,
            ClientId = 1,
            CityId = 1,
            CategoryId = 1,
            Title = "Leaking tap",
            Description = "The kitchen tap leaks.",
            Status = RequestStatus.Pending
        });

        var mine = new Offer { Id = 100, RequestId = 10, TechnicianId = 2, Price = 250m, EstimatedHours = 3 };
        var other = new Offer { Id = 101, RequestId = 10, TechnicianId = 3, Price = 300m, EstimatedHours = 2 };

        db.Offers.AddRange(mine, other);

        await db.SaveChangesAsync();

        return (db, 10, 1, mine, other);
    }

    [Fact]
    public async Task AcceptAsync_accepts_the_offer_rejects_the_rest_assigns_the_technician_and_notifies_everyone()
    {
        var (db, requestId, clientId, mine, other) = await SeedTwoOffersAsync();
        var service = NewService(db);

        await service.AcceptAsync(mine.Id, clientId);

        var savedMine = await db.Offers.AsNoTracking().FirstAsync(o => o.Id == mine.Id);
        var savedOther = await db.Offers.AsNoTracking().FirstAsync(o => o.Id == other.Id);
        var savedRequest = await db.RepairRequests.AsNoTracking().FirstAsync(r => r.Id == requestId);

        Assert.Equal(OfferStatus.Accepted, savedMine.Status);
        Assert.Equal(OfferStatus.Rejected, savedOther.Status);
        Assert.Equal(RequestStatus.Accepted, savedRequest.Status);
        Assert.Equal(2, savedRequest.AssignedTechnicianId);

        var history = await db.RequestStatusHistories.AsNoTracking()
            .SingleAsync(h => h.RequestId == requestId);

        Assert.Equal(RequestStatus.Pending, history.FromStatus!.Value);
        Assert.Equal(RequestStatus.Accepted, history.ToStatus);
        Assert.Equal(clientId, history.ChangedByUserId);

        var notifications = await db.Notifications.AsNoTracking().ToListAsync();

        Assert.Equal(2, notifications.Count);
        Assert.Contains(notifications, n => n.UserId == 2 && n.Title == "تم قبول عرضك");
        Assert.Contains(notifications, n => n.UserId == 3 && n.Title == "تم إغلاق عرضك");
        Assert.All(notifications, n => Assert.Equal(requestId, n.RequestId));
    }

    [Fact]
    public async Task AcceptAsync_refuses_a_second_accept_on_the_same_request()
    {
        var (db, _, clientId, mine, other) = await SeedTwoOffersAsync();
        var service = NewService(db);

        await service.AcceptAsync(mine.Id, clientId);

        var second = await Assert.ThrowsAsync<ConflictException>(() => service.AcceptAsync(other.Id, clientId));

        Assert.Contains("already", second.Message, StringComparison.OrdinalIgnoreCase);
    }

    [Fact]
    public async Task AcceptAsync_hides_an_offer_that_belongs_to_another_clients_request()
    {
        var (db, _, _, mine, _) = await SeedTwoOffersAsync();
        var service = NewService(db);

        await Assert.ThrowsAsync<NotFoundException>(() => service.AcceptAsync(mine.Id, 999));
    }

    [Fact]
    public async Task AcceptAsync_refuses_an_offer_that_is_no_longer_pending()
    {
        var (db, _, clientId, mine, _) = await SeedTwoOffersAsync();

        mine.Status = OfferStatus.Withdrawn;
        await db.SaveChangesAsync();

        var service = NewService(db);

        await Assert.ThrowsAsync<BusinessRuleException>(() => service.AcceptAsync(mine.Id, clientId));
    }

    [Fact]
    public async Task GetForRequestAsync_returns_the_average_rating_and_sorts_by_price_time_and_rating()
    {
        var (db, requestId, clientId, _, _) = await SeedTwoOffersAsync();

        db.Reviews.AddRange(
            new Review { Id = 1, RequestId = 10, ClientId = 1, TechnicianId = 2, Rating = 3 },
            new Review { Id = 2, RequestId = 10, ClientId = 1, TechnicianId = 2, Rating = 4 },
            new Review { Id = 3, RequestId = 10, ClientId = 1, TechnicianId = 3, Rating = 5 },
            new Review { Id = 4, RequestId = 10, ClientId = 1, TechnicianId = 3, Rating = 1, IsHidden = true });

        await db.SaveChangesAsync();

        var service = NewService(db);

        var byPrice = await service.GetForRequestAsync(requestId, clientId, "price");

        Assert.Equal(new[] { 250d, 300d }, byPrice.Select(o => (double)o.Price));
        Assert.Equal(3.5d, byPrice[0].AverageRating, 2);
        Assert.Equal(5d, byPrice[1].AverageRating, 2);
        Assert.Equal("Tech A", byPrice[0].TechnicianName);

        var byRating = await service.GetForRequestAsync(requestId, clientId, "rating");

        Assert.Equal(new long[] { 3, 2 }, byRating.Select(o => o.TechnicianId));
        Assert.Equal("Tech B", byRating[0].TechnicianName);

        var byTime = await service.GetForRequestAsync(requestId, clientId, "time");

        Assert.Equal(new[] { 2, 3 }, byTime.Select(o => o.EstimatedHours));
    }

    [Fact]
    public async Task GetForRequestAsync_rejects_an_unknown_sort_instead_of_silently_sorting_by_price()
    {
        var (db, requestId, clientId, _, _) = await SeedTwoOffersAsync();
        var service = NewService(db);

        await Assert.ThrowsAsync<BusinessRuleException>(
            () => service.GetForRequestAsync(requestId, clientId, "cheapest"));
    }

    [Fact]
    public async Task CreateAsync_refuses_a_second_live_offer_from_the_same_technician()
    {
        var (db, requestId, _, _, _) = await SeedTwoOffersAsync();
        var service = NewService(db);

        await Assert.ThrowsAsync<BusinessRuleException>(
            () => service.CreateAsync(new CreateOfferDto(requestId, 200m, 1, null), technicianId: 2));
    }

    [Fact]
    public async Task CreateAsync_allows_offering_again_after_withdrawing()
    {
        var (db, requestId, _, mine, _) = await SeedTwoOffersAsync();
        var service = NewService(db);

        await service.WithdrawAsync(mine.Id, technicianId: 2);

        var recreated = await service.CreateAsync(
            new CreateOfferDto(requestId, 220m, 2, "Second look"), technicianId: 2);

        Assert.Equal(220m, recreated.Price);
        Assert.Equal(OfferStatus.Pending, recreated.Status);

        var live = await db.Offers.AsNoTracking()
            .Where(o => o.RequestId == requestId && o.TechnicianId == 2 && o.Status != OfferStatus.Withdrawn)
            .CountAsync();

        Assert.Equal(1, live);
    }

    [Fact]
    public async Task CreateAsync_refuses_a_request_that_is_no_longer_open()
    {
        var (db, requestId, clientId, mine, _) = await SeedTwoOffersAsync();
        var service = NewService(db);

        await service.AcceptAsync(mine.Id, clientId);

        await Assert.ThrowsAsync<BusinessRuleException>(
            () => service.CreateAsync(new CreateOfferDto(requestId, 200m, 1, null), technicianId: 3));
    }

    [Fact]
    public async Task CreateAsync_notifies_the_client_and_returns_the_technician_name()
    {
        var (db, requestId, clientId, _, _) = await SeedTwoOffersAsync();
        var service = NewService(db);

        var dto = await service.CreateAsync(new CreateOfferDto(requestId, 180m, 4, "  Cheap and quick  "), technicianId: 4);

        Assert.Equal("Tech C", dto.TechnicianName);
        Assert.Equal("Cheap and quick", dto.Note);
        Assert.Equal(OfferStatus.Pending, dto.Status);

        var notification = await db.Notifications.AsNoTracking().SingleAsync(n => n.UserId == clientId);

        Assert.Equal(requestId, notification.RequestId);
        Assert.Contains("Tech C", notification.Message);
        Assert.False(notification.IsRead);
    }
}
