using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.Contracts.Reviews;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using FixItForMe.Business.Exceptions;

namespace FixItForMe.Business.Services;

public class ReviewService : IReviewService
{
    private readonly IReviewRepository _reviewRepository;
    private readonly ICurrentUser _currentUser;
    private readonly IUnitOfWork _unitOfWork;

    public ReviewService(
        IReviewRepository reviewRepository,
        ICurrentUser currentUser,
        IUnitOfWork unitOfWork)
    {
        _reviewRepository = reviewRepository;
        _currentUser = currentUser;
        _unitOfWork = unitOfWork;
    }

    public async Task<ReviewDto> CreateAsync(
        CreateReviewRequest request,
        CancellationToken ct = default)
    {
        if (_currentUser.Role != UserRole.Client)
            throw new ForbiddenException("Only clients can create reviews.");

        var clientId = _currentUser.RequiredUserId;

        var repairRequest = await _reviewRepository.GetCompletedRequestAsync(
            request.RequestId,
            clientId,
            ct);

        if (repairRequest is null)
            throw new NotFoundException("Completed repair request not found.");

        if (await _reviewRepository.ExistsForRequestAsync(request.RequestId, ct))
            throw new ConflictException("This request has already been reviewed.");

        var review = new Review
        {
            RequestId = repairRequest.Id,
            ClientId = clientId,
            TechnicianId = repairRequest.AssignedTechnicianId!.Value,
            Rating = request.Rating,
            Comment = request.Comment?.Trim(),
            IsHidden = false,
            CreatedAt = DateTimeOffset.UtcNow
        };

        await _reviewRepository.AddAsync(review, ct);
        await _unitOfWork.SaveChangesAsync(ct);

        return new ReviewDto(
            review.Id,
            review.RequestId,
            review.Rating,
            review.Comment,
            review.CreatedAt);
    }

    public async Task<PagedResult<ReviewDto>> GetTechnicianReviewsAsync(
        long technicianId,
        int page,
        int pageSize,
        CancellationToken ct = default)
    {
        var (items, total) = await _reviewRepository.GetTechnicianReviewsAsync(
            technicianId,
            page,
            pageSize,
            ct);

        var reviews = items.Select(r => new ReviewDto(
            r.Id,
            r.RequestId,
            r.Rating,
            r.Comment,
            r.CreatedAt)).ToList();

        return new PagedResult<ReviewDto>(
            reviews,
            total,
            page,
            pageSize);
    }
}