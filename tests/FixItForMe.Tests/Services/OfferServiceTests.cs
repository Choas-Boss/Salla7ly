using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Interfaces;
using FixItForMe.Business.Services;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.Contracts.Offers;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using FluentValidation;
using FluentValidation.Results;
using Microsoft.EntityFrameworkCore;
using Moq;
using Xunit;

namespace FixItForMe.Tests.Services;

public class OfferServiceTests
{
    // كل RepairRequest و Offer محتاجين RowVersion إجباري، فعملنا هيلبر واحد بيديها قيمة وهمية
    private static byte[] NewRowVersion() => Guid.NewGuid().ToByteArray();

    private static AppDbContext CreateDb()
    {
        var dbName = Guid.NewGuid().ToString();
        var options = new DbContextOptionsBuilder<AppDbContext>()
            .UseInMemoryDatabase(dbName)
            .ConfigureWarnings(w =>
                w.Ignore(Microsoft.EntityFrameworkCore.Diagnostics.InMemoryEventId.TransactionIgnoredWarning))
            .Options;
        return new AppDbContext(options);
    }

    private static (OfferService service, AppDbContext db) CreateService(long currentUserId)
    {
        var db = CreateDb();

        var currentUser = new Mock<ICurrentUser>();
        currentUser.Setup(u => u.UserId).Returns(currentUserId);

        var validator = new Mock<IValidator<CreateOfferDto>>();
        validator.Setup(v => v.ValidateAsync(It.IsAny<CreateOfferDto>(), It.IsAny<CancellationToken>()))
            .ReturnsAsync(new ValidationResult());

        var notifications = new Mock<INotificationService>();
        notifications.Setup(n => n.CreateAsync(
                It.IsAny<long>(), It.IsAny<string>(), It.IsAny<string>(),
                It.IsAny<long?>(), It.IsAny<CancellationToken>()))
            .Returns(Task.CompletedTask);

        var service = new OfferService(db, currentUser.Object, validator.Object, notifications.Object);
        return (service, db);
    }

    [Fact]
    public async Task AcceptAsync_WhenOfferIsPending_AcceptsItAndRejectsOthers()
    {
        // Arrange
        const long clientId = 1;
        const long winningTechId = 2;
        const long losingTechId = 3;

        var (service, db) = CreateService(clientId);

        var request = new RepairRequest
        {
            Id = 100,
            ClientId = clientId,
            Status = RequestStatus.Pending,
            Title = "تسريب مياه",
            RowVersion = NewRowVersion()
        };
        db.RepairRequests.Add(request);

        var winningOffer = new Offer
        {
            Id = 10,
            RequestId = request.Id,
            TechnicianId = winningTechId,
            Price = 200,
            EstimatedHours = 2,
            Status = OfferStatus.Pending,
            RowVersion = NewRowVersion()
        };
        var losingOffer = new Offer
        {
            Id = 11,
            RequestId = request.Id,
            TechnicianId = losingTechId,
            Price = 150,
            EstimatedHours = 3,
            Status = OfferStatus.Pending,
            RowVersion = NewRowVersion()
        };
        db.Offers.AddRange(winningOffer, losingOffer);
        await db.SaveChangesAsync();

        // Act
        await service.AcceptAsync(winningOffer.Id);

        // Assert
        var updatedRequest = await db.RepairRequests.FirstAsync(r => r.Id == request.Id);
        Assert.Equal(RequestStatus.Accepted, updatedRequest.Status);

        var updatedWinning = await db.Offers.FirstAsync(o => o.Id == winningOffer.Id);
        Assert.Equal(OfferStatus.Accepted, updatedWinning.Status);

        var updatedLosing = await db.Offers.FirstAsync(o => o.Id == losingOffer.Id);
        Assert.Equal(OfferStatus.Rejected, updatedLosing.Status);
    }

    [Fact]
    public async Task AcceptAsync_WhenCallerIsNotTheClient_ThrowsForbidden()
    {
        // Arrange
        const long clientId = 1;
        const long someoneElseId = 999;

        var (service, db) = CreateService(someoneElseId);

        var request = new RepairRequest
        {
            Id = 200,
            ClientId = clientId,
            Status = RequestStatus.Pending,
            Title = "عطل كهرباء",
            RowVersion = NewRowVersion()
        };
        db.RepairRequests.Add(request);

        var offer = new Offer
        {
            Id = 20,
            RequestId = request.Id,
            TechnicianId = 5,
            Price = 100,
            EstimatedHours = 1,
            Status = OfferStatus.Pending,
            RowVersion = NewRowVersion()
        };
        db.Offers.Add(offer);
        await db.SaveChangesAsync();

        // Act & Assert
        await Assert.ThrowsAsync<ForbiddenException>(() => service.AcceptAsync(offer.Id));
    }

    [Fact]
    public async Task AcceptAsync_WhenOfferAlreadyDecided_ThrowsBusinessRuleException()
    {
        // Arrange
        const long clientId = 1;
        var (service, db) = CreateService(clientId);

        var request = new RepairRequest
        {
            Id = 300,
            ClientId = clientId,
            Status = RequestStatus.Pending,
            Title = "صيانة تكييف",
            RowVersion = NewRowVersion()
        };
        db.RepairRequests.Add(request);

        var offer = new Offer
        {
            Id = 30,
            RequestId = request.Id,
            TechnicianId = 5,
            Price = 100,
            EstimatedHours = 1,
            Status = OfferStatus.Withdrawn, // already decided
            RowVersion = NewRowVersion()
        };
        db.Offers.Add(offer);
        await db.SaveChangesAsync();

        // Act & Assert
        await Assert.ThrowsAsync<BusinessRuleException>(() => service.AcceptAsync(offer.Id));
    }

    [Fact]
    public async Task CreateAsync_WhenTechnicianAlreadyOffered_ThrowsBusinessRuleException()
    {
        // Arrange
        const long clientId = 1;
        const long techId = 2;
        var (service, db) = CreateService(techId);

        var request = new RepairRequest
        {
            Id = 400,
            ClientId = clientId,
            Status = RequestStatus.Pending,
            Title = "دهانات",
            RowVersion = NewRowVersion()
        };
        db.RepairRequests.Add(request);
        db.Offers.Add(new Offer
        {
            Id = 40,
            RequestId = request.Id,
            TechnicianId = techId,
            Price = 50,
            EstimatedHours = 1,
            Status = OfferStatus.Pending,
            RowVersion = NewRowVersion()
        });
        await db.SaveChangesAsync();

        var dto = new CreateOfferDto(request.Id, 60, 2, null);

        // Act & Assert
        await Assert.ThrowsAsync<BusinessRuleException>(() => service.CreateAsync(dto));
    }

    [Fact]
    public async Task CreateAsync_WhenClientOffersOnOwnRequest_ThrowsBusinessRuleException()
    {
        // Arrange
        const long clientId = 1;
        var (service, db) = CreateService(clientId);

        var request = new RepairRequest
        {
            Id = 500,
            ClientId = clientId,
            Status = RequestStatus.Pending,
            Title = "سباكة",
            RowVersion = NewRowVersion()
        };
        db.RepairRequests.Add(request);
        await db.SaveChangesAsync();

        var dto = new CreateOfferDto(request.Id, 60, 2, null);

        // Act & Assert
        await Assert.ThrowsAsync<BusinessRuleException>(() => service.CreateAsync(dto));
    }
}