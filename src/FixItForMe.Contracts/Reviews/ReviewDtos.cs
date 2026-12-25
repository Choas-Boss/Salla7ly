namespace FixItForMe.Contracts.Reviews;

public record CreateReviewRequest(
    long RequestId,
    int Rating,
    string? Comment
);

public record ReviewDto(
    long Id,
    long RequestId,
    int Rating,
    string? Comment,
    DateTimeOffset CreatedAt
);