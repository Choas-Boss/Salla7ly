using FixItForMe.Business.Exceptions;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.Contracts.Jobs;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

public class JobService(AppDbContext context) : IJobService
{
    public async Task<JobDto> GetAsync(long requestId, long userId)
    {
        var request = await LoadAsync(requestId);
        EnsureParticipant(request, userId);
        return await BuildDtoAsync(request);
    }

    public Task<JobDto> StartAsync(long requestId, long userId) =>
        ChangeStatusAsync(requestId, userId, RequestStatus.Accepted, RequestStatus.InProgress);

    public Task<JobDto> CompleteAsync(long requestId, long userId) =>
        ChangeStatusAsync(requestId, userId, RequestStatus.InProgress, RequestStatus.Completed);

    public async Task<AssignedJobAddressDto> GetAssignedJobAddressAsync(
    long requestId,
    long technicianId)
    {
        var address = await context.AssignedJobAddresses
            .AsNoTracking()
            .FirstOrDefaultAsync(a =>
                a.RequestId == requestId &&
                a.TechnicianUserId == technicianId);

        if (address is null)
            throw new NotFoundException("Job address not found.");

        return new AssignedJobAddressDto(
            address.RequestId,
            address.Street,
            address.Details,
            address.Latitude,
            address.Longitude
        );
    }

    private async Task<JobDto> ChangeStatusAsync(
        long requestId, long userId, RequestStatus expectedFrom, RequestStatus to)
    {
        var request = await LoadAsync(requestId);

        // Only the assigned technician can move the job forward
        if (request.AssignedTechnicianId != userId)
            throw new NotFoundException("Job not found.");

        if (request.Status != expectedFrom)
            throw new BusinessRuleException(
                $"Cannot change status from {request.Status} to {to}. Expected current status: {expectedFrom}.");

        var now = DateTimeOffset.UtcNow;

        context.RequestStatusHistories.Add(new RequestStatusHistory
        {
            RequestId = request.Id,
            FromStatus = request.Status,
            ToStatus = to,
            ChangedByUserId = userId,
            ChangedAt = now
        });

        request.Status = to;
        request.UpdatedAt = now;

        try
        {
            await context.SaveChangesAsync();
        }
        catch (DbUpdateConcurrencyException)
        {
            throw new ConflictException("The request was modified by someone else. Please refresh and try again.");
        }

        return await BuildDtoAsync(request);
    }

    private async Task<RepairRequest> LoadAsync(long requestId)
    {
        var request = await context.RepairRequests
            .Include(r => r.AssignedTechnician)
            .FirstOrDefaultAsync(r => r.Id == requestId);

        return request ?? throw new NotFoundException("Job not found.");
    }

    // Visible only to the client who owns the request and the assigned technician
    private static void EnsureParticipant(RepairRequest request, long userId)
    {
        if (request.ClientId != userId && request.AssignedTechnicianId != userId)
            throw new NotFoundException("Job not found.");
    }

    private async Task<JobDto> BuildDtoAsync(RepairRequest request)
    {
        var acceptedPrice = await context.Offers
            .AsNoTracking()
            .Where(o => o.RequestId == request.Id && o.Status == OfferStatus.Accepted)
            .Select(o => (decimal?)o.Price)
            .FirstOrDefaultAsync();

        var history = await context.RequestStatusHistories
            .AsNoTracking()
            .Where(h => h.RequestId == request.Id)
            .OrderBy(h => h.ChangedAt)
            .Select(h => new JobStatusHistoryItemDto(h.FromStatus, h.ToStatus, h.ChangedAt))
            .ToListAsync();

        return new JobDto(
            request.Id,
            request.Title,
            request.Status,
            request.AssignedTechnicianId,
            request.AssignedTechnician?.FullName,
            acceptedPrice,
            history);
    }
}