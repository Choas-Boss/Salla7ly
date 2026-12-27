using FixItForMe.Contracts.Notifications;

namespace FixItForMe.Business.Interfaces;

public interface INotificationService
{
    Task CreateAsync(long userId, string title, string message,
        long? requestId = null, CancellationToken ct = default);

    // Polling: pass the highest id the client already has and get only what is newer.
    Task<IReadOnlyList<NotificationDto>> GetMineAsync(
        long userId, long? afterId = null, bool onlyUnread = false, CancellationToken ct = default);

    Task<int> GetUnreadCountAsync(long userId, CancellationToken ct = default);

    Task MarkReadAsync(long notificationId, long userId, CancellationToken ct = default);
}
