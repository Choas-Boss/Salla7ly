namespace FixItForMe.Contracts.Notifications;

public record NotificationDto(
    long Id,
    long? RequestId,
    string Title,
    string Message,
    bool IsRead,
    DateTimeOffset CreatedAt
);