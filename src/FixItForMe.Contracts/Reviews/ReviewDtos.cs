namespace FixItForMe.Contracts.Reviews;

public record CreateReviewRequest(
    int RequestId,
    int Rating,
    string? Comment
);

public record ReviewDto(
    int Id,
    int RequestId,
    int Rating,
    string? Comment,
    DateTime CreatedAt
);
