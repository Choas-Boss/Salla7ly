using Contracts.Requests;
using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Interfaces;
using FixItForMe.Business.Mapping;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Repositories;
using FixItForMe.Contracts.Common;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Business.Services;

public class RepairRequestService : IRepairRequestService
{
    private readonly IRepairRequestRepository _repo;
    private readonly ICurrentUser _currentUser;
    private readonly IUnitOfWork _unitOfWork;

    public RepairRequestService(
        IRepairRequestRepository repo,
        ICurrentUser currentUser,
        IUnitOfWork unitOfWork)
    {
        _repo = repo;
        _currentUser = currentUser;
        _unitOfWork = unitOfWork;
    }

    public async Task<RepairRequestDetailsDto> CreateAsync(
        CreateRepairRequestDto dto,
        CancellationToken ct = default)
    {
        if (_currentUser.Role != UserRole.Client)
            throw new ForbiddenException("Only clients can create repair requests.");

        if (!await _repo.CityExistsAsync(dto.CityId, ct))
            throw new NotFoundException("City not found.");

        if (!await _repo.CategoryExistsAsync(dto.CategoryId, ct))
            throw new NotFoundException("Category not found.");

        if (dto.IsEmergency)
        {
            if (dto.HazardTypeId is null)
                throw new AppValidationException("Hazard type is required for emergency requests.");

            if (!await _repo.HazardTypeExistsAsync(dto.HazardTypeId.Value, ct))
                throw new NotFoundException("Hazard type not found.");
        }

        var entity = dto.ToEntity(_currentUser.RequiredUserId);

        await _repo.AddAsync(entity, ct);
        await _unitOfWork.SaveChangesAsync(ct);

        return entity.ToDetailsDto();
    }

    public async Task<PagedResult<RepairRequestSummaryDto>> GetMineAsync(
    int page,
    int pageSize,
    CancellationToken ct = default)
    {
        if (_currentUser.Role != UserRole.Client)
            throw new ForbiddenException("Only clients can view their repair requests.");

        var (items, total) = await _repo.GetMineAsync(
            _currentUser.RequiredUserId,
            page,
            pageSize,
            ct);

        var result = items
            .Select(request => request.ToSummaryDto())
            .ToList();

        return new PagedResult<RepairRequestSummaryDto>(
            result,
            total,
            page,
            pageSize);
    }

    public async Task<RepairRequestDetailsDto> GetDetailsAsync(
        long id,
        CancellationToken ct = default)
    {
        if (_currentUser.Role != UserRole.Client)
            throw new ForbiddenException("Only clients can view their repair requests.");

        var request = await _repo.GetDetailsAsync(
            id,
            _currentUser.RequiredUserId,
            ct);

        if (request is null)
            throw new NotFoundException("Repair request not found.");

        return request.ToDetailsDto();
    }

    public async Task CancelAsync(
    long id,
    CancelRequestDto dto,
    CancellationToken ct = default)
    {
        if (_currentUser.Role != UserRole.Client)
            throw new ForbiddenException("Only clients can cancel repair requests.");

        var request = await _repo.GetForUpdateAsync(
            id,
            _currentUser.RequiredUserId,
            ct);

        if (request is null)
            throw new NotFoundException("Repair request not found.");

        if (request.Status != FixItForMe.Contracts.Common.RequestStatus.Pending)
            throw new BusinessRuleException(
                "Only pending repair requests can be cancelled.");

        var reason = dto.Reason?.Trim();

        if (reason?.Length > 500)
            throw new AppValidationException(
                "Cancellation reason cannot exceed 500 characters.");

        var now = DateTime.UtcNow;

        request.StatusHistory.Add(new RequestStatusHistory
        {
            FromStatus = request.Status,
            ToStatus = FixItForMe.Contracts.Common.RequestStatus.Cancelled,
            ChangedByUserId = _currentUser.RequiredUserId,
            Reason = reason,
            ChangedAt = now
        });

        request.Status = FixItForMe.Contracts.Common.RequestStatus.Cancelled;
        request.UpdatedAt = now;

        try
        {
            await _unitOfWork.SaveChangesAsync(ct);
        }
        catch (DbUpdateConcurrencyException)
        {
            throw new ConflictException(
                "The repair request was modified by another user. Please refresh and try again.");
        }
    }

    public async Task<PagedResult<OpenRequestFeedItemDto>> GetOpenFeedAsync(
    OpenFeedFilterDto filter,
    CancellationToken ct = default)
    {
        if (_currentUser.Role != UserRole.Technician)
            throw new ForbiddenException("Only technicians can view the open feed.");

        var technicianId = _currentUser.RequiredUserId;

        if (!await _repo.IsVerifiedTechnicianAsync(technicianId, ct))
            throw new ForbiddenException("Only verified technicians can view the open feed.");

        var (items, total) = await _repo.GetOpenFeedAsync(
            technicianId,
            filter,
            ct);

        return new PagedResult<OpenRequestFeedItemDto>(
            items,
            total,
            filter.Page,
            filter.PageSize);
    }
}