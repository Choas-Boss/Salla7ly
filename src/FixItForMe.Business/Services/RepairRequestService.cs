using Contracts.Requests;
using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Interfaces;
using FixItForMe.Business.Mapping;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Repositories;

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
}