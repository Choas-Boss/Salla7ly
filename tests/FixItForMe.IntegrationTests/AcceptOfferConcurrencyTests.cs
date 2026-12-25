using System.Text.Json;
using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Interfaces;
using FixItForMe.Business.Services;
using FixItForMe.Business.Validators;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;
using Xunit;

namespace FixItForMe.IntegrationTests;

// Runs against the same SQL Server database the API uses (connection string read from
// src/FixItForMe.Api/appsettings*.json). It creates its own test rows and deletes them at the end.
public class AcceptOfferConcurrencyTests
{
    [Fact]
    public async Task Accepting_two_offers_at_once_only_one_succeeds()
    {
        var rnd = new Random();
        long clientId = 0, tech1Id = 0, tech2Id = 0, requestId = 0;

        try
        {
            // ---------- Arrange ----------
            await using (var db = NewDb())
            {
                long categoryId = await db.Categories.Select(c => c.Id).FirstAsync();
                long cityId = await db.Cities.Select(c => c.Id).FirstAsync();

                var client = NewUser("Test Client", UserRole.Client, rnd);
                var tech1 = NewUser("Test Tech 1", UserRole.Technician, rnd);
                var tech2 = NewUser("Test Tech 2", UserRole.Technician, rnd);
                db.Users.AddRange(client, tech1, tech2);
                await db.SaveChangesAsync();

                clientId = client.Id;
                tech1Id = tech1.Id;
                tech2Id = tech2.Id;

                var request = new RepairRequest
                {
                    ClientId = client.Id,
                    CategoryId = categoryId,
                    CityId = cityId,
                    Title = "Concurrency test",
                    Description = "Created by AcceptOfferConcurrencyTests",
                    Status = RequestStatus.Pending,
                    Address = new RequestAddress { Street = "Test street", Details = "Test" }
                };
                db.RepairRequests.Add(request);
                await db.SaveChangesAsync();
                requestId = request.Id;

                db.Offers.AddRange(
                    new Offer { RequestId = request.Id, TechnicianId = tech1.Id, Price = 200, EstimatedHours = 2 },
                    new Offer { RequestId = request.Id, TechnicianId = tech2.Id, Price = 300, EstimatedHours = 3 });
                await db.SaveChangesAsync();
            }

            List<long> offerIds;
            await using (var db = NewDb())
            {
                offerIds = await db.Offers
                    .Where(o => o.RequestId == requestId)
                    .Select(o => o.Id)
                    .ToListAsync();
            }
            Assert.Equal(2, offerIds.Count);

            // ---------- Act: two accepts at the same time, each with its own DbContext ----------
            async Task<Exception?> TryAccept(long offerId)
            {
                try
                {
                    await using var db = NewDb();
                    var service = new OfferService(
                        db, new FakeCurrentUser(clientId), new CreateOfferValidator(), new NotificationService(db));
                    await service.AcceptAsync(offerId);
                    return null;
                }
                catch (Exception ex)
                {
                    return ex;
                }
            }

            var results = await Task.WhenAll(
                Task.Run(() => TryAccept(offerIds[0])),
                Task.Run(() => TryAccept(offerIds[1])));

            // ---------- Assert ----------
            Assert.Equal(1, results.Count(r => r is null));
            Assert.Equal(1, results.Count(r => r is ConflictException));

            await using (var db = NewDb())
            {
                var offers = await db.Offers.Where(o => o.RequestId == requestId).ToListAsync();
                Assert.Equal(1, offers.Count(o => o.Status == OfferStatus.Accepted));
                Assert.Equal(1, offers.Count(o => o.Status == OfferStatus.Rejected));

                var request = await db.RepairRequests.SingleAsync(r => r.Id == requestId);
                Assert.Equal(RequestStatus.Accepted, request.Status);
            }
        }
        finally
        {
            await Cleanup(requestId, new[] { clientId, tech1Id, tech2Id });
        }
    }

    // ---------- helpers ----------

    private static User NewUser(string name, UserRole role, Random rnd)
    {
        string suffix = rnd.Next(10_000_000, 99_999_999).ToString();
        return new User
        {
            FullName = name,
            PhoneE164 = "+2010" + suffix,
            Email = $"test{suffix}@concurrency.test",
            PasswordHash = "not-a-real-hash",
            Role = role
        };
    }

    private static async Task Cleanup(long requestId, long[] userIds)
    {
        await using var db = NewDb();
        var ids = userIds.Where(i => i != 0).ToList();

        if (requestId != 0)
        {
            await db.Notifications.Where(n => n.RequestId == requestId).ExecuteDeleteAsync();
            await db.Offers.Where(o => o.RequestId == requestId).ExecuteDeleteAsync();
            await db.RequestAddresses.Where(a => a.RequestId == requestId).ExecuteDeleteAsync();
            await db.RepairRequests.Where(r => r.Id == requestId).ExecuteDeleteAsync();
        }
        if (ids.Count > 0)
        {
            await db.Notifications.Where(n => ids.Contains(n.UserId)).ExecuteDeleteAsync();
            await db.Users.Where(u => ids.Contains(u.Id)).ExecuteDeleteAsync();
        }
    }

    private static AppDbContext NewDb() =>
        new(new DbContextOptionsBuilder<AppDbContext>().UseSqlServer(ConnectionString.Value).Options);

    private sealed class FakeCurrentUser(long userId) : ICurrentUser
    {
        public bool IsAuthenticated => true;
        public long? UserId => userId;
        public UserRole? Role => UserRole.Client;
        public long RequiredUserId => userId;
    }

    // Finds the API's appsettings file by walking up from the test's bin folder.
    private static class ConnectionString
    {
        public static readonly string Value = Load();

        private static string Load()
        {
            var dir = new DirectoryInfo(AppContext.BaseDirectory);
            while (dir != null)
            {
                var apiDir = Path.Combine(dir.FullName, "src", "FixItForMe.Api");
                if (Directory.Exists(apiDir))
                {
                    foreach (var file in new[] { "appsettings.Development.json", "appsettings.json" })
                    {
                        var path = Path.Combine(apiDir, file);
                        if (!File.Exists(path)) continue;

                        using var doc = JsonDocument.Parse(File.ReadAllText(path),
                            new JsonDocumentOptions { CommentHandling = JsonCommentHandling.Skip, AllowTrailingCommas = true });
                        if (doc.RootElement.TryGetProperty("ConnectionStrings", out var cs) &&
                            cs.TryGetProperty("Default", out var def) &&
                            !string.IsNullOrWhiteSpace(def.GetString()))
                            return def.GetString()!;
                    }
                }
                dir = dir.Parent;
            }
            throw new InvalidOperationException(
                "Could not find ConnectionStrings:Default in src/FixItForMe.Api/appsettings*.json");
        }
    }
}