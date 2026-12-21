using FixItForMe.Business.Exceptions;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.Contracts.Jobs;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

public class JobPartService(AppDbContext context) : IJobPartService
{
    public async Task<IReadOnlyList<JobPartDto>> ListAsync(long requestId, long userId)
    {
        var request = await LoadRequestAsync(requestId);
        EnsureParticipant(request, userId);

        return await context.JobParts
            .AsNoTracking()
            .Where(p => p.RequestId == requestId)
            .OrderBy(p => p.CreatedAt)
            .Select(p => new JobPartDto(
                p.Id, p.RequestId, p.Name, p.UnitPrice, p.Quantity,
                p.UnitPrice * p.Quantity, p.Status, p.CreatedAt, p.DecidedAt))
            .ToListAsync();
    }

    public async Task<JobPartDto> ProposeAsync(long requestId, long userId, ProposePartRequest request)
    {
        var job = await LoadRequestAsync(requestId);

        // Only the assigned technician can propose parts
        if (job.AssignedTechnicianId != userId)
            throw new NotFoundException("Job not found.");

        if (job.Status != RequestStatus.InProgress)
            throw new BusinessRuleException("Parts can only be proposed while the job is in progress.");

        CreateJobPartValidator.Validate(request);

        var part = new JobPart
        {
            RequestId = requestId,
            Name = request.Name.Trim(),
            UnitPrice = request.UnitPrice,
            Quantity = request.Quantity,
            Status = JobPartStatus.Proposed
        };

        context.JobParts.Add(part);
        await context.SaveChangesAsync();

        return ToDto(part);
    }

    public async Task<JobPartDto> DecideAsync(long requestId, long partId, long userId, DecidePartRequest request)
    {
        var job = await LoadRequestAsync(requestId);

        // Only the client who owns the request can decide
        if (job.ClientId != userId)
            throw new NotFoundException("Job not found.");

        var part = await context.JobParts
            .FirstOrDefaultAsync(p => p.Id == partId && p.RequestId == requestId)
            ?? throw new NotFoundException("Part not found.");

        if (part.Status != JobPartStatus.Proposed)
            throw new BusinessRuleException("This part has already been decided.");

        part.Status = request.Approve ? JobPartStatus.Approved : JobPartStatus.Rejected;
        part.DecidedAt = DateTimeOffset.UtcNow;

        await context.SaveChangesAsync();

        return ToDto(part);
    }

    public async Task<JobCostSummaryDto> GetCostSummaryAsync(long requestId, long userId)
    {
        var job = await LoadRequestAsync(requestId);
        EnsureParticipant(job, userId);

        var offerPrice = await context.Offers
            .AsNoTracking()
            .Where(o => o.RequestId == requestId && o.Status == OfferStatus.Accepted)
            .Select(o => o.Price)
            .FirstOrDefaultAsync();

        var approved = await context.JobParts
            .AsNoTracking()
            .Where(p => p.RequestId == requestId && p.Status == JobPartStatus.Approved)
            .SumAsync(p => p.UnitPrice * p.Quantity);

        var pending = await context.JobParts
            .AsNoTracking()
            .Where(p => p.RequestId == requestId && p.Status == JobPartStatus.Proposed)
            .SumAsync(p => p.UnitPrice * p.Quantity);

        // Rejected parts are excluded; pending parts are shown but not counted in the total
        return new JobCostSummaryDto(requestId, offerPrice, approved, pending, offerPrice + approved);
    }

    private async Task<RepairRequest> LoadRequestAsync(long requestId) =>
        await context.RepairRequests.AsNoTracking().FirstOrDefaultAsync(r => r.Id == requestId)
        ?? throw new NotFoundException("Job not found.");

    private static void EnsureParticipant(RepairRequest request, long userId)
    {
        if (request.ClientId != userId && request.AssignedTechnicianId != userId)
            throw new NotFoundException("Job not found.");
    }

    private static JobPartDto ToDto(JobPart p) => new(
        p.Id, p.RequestId, p.Name, p.UnitPrice, p.Quantity,
        p.UnitPrice * p.Quantity, p.Status, p.CreatedAt, p.DecidedAt);
}