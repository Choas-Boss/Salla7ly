using FixItForMe.Contracts.Notifications;

namespace FixItForMe.Business.Interfaces;

public interface INotificationService
{
    Task<IReadOnlyList<NotificationDto>> GetForUserAsync(long userId, bool unreadOnly = false, CancellationToken ct = default);
    Task<int> GetUnreadCountAsync(long userId, CancellationToken ct = default);
    Task MarkAsReadAsync(long notificationId, long userId, CancellationToken ct = default);
    Task MarkAllAsReadAsync(long userId, CancellationToken ct = default);

    Task CreateAsync(long userId, string title, string message,
        long? requestId = null, CancellationToken ct = default);
}