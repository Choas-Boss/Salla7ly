using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Notifications;
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Entities;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Business.Services;

public class NotificationService(AppDbContext context) : INotificationService
{
    public async Task CreateAsync(long userId, string title, string message,
        long? requestId = null, CancellationToken ct = default)
    {
        context.Notifications.Add(new Notification
        {
            UserId = userId,
            RequestId = requestId,
            Title = title,
            Message = message
        });

        await context.SaveChangesAsync(ct);
    }

    public async Task<IReadOnlyList<NotificationDto>> GetMineAsync(
        long userId, long? afterId = null, bool onlyUnread = false, CancellationToken ct = default)
    {
        var query = context.Notifications
            .AsNoTracking()
            .Where(n => n.UserId == userId);

        if (onlyUnread)
            query = query.Where(n => !n.IsRead);

        if (afterId.HasValue)
            query = query.Where(n => n.Id > afterId.Value);

        return await query
            .OrderBy(n => n.Id)
            .Select(n => new NotificationDto(
                n.Id, n.RequestId, n.Title, n.Message, n.IsRead, n.CreatedAt))
            .ToListAsync(ct);
    }

    public Task<int> GetUnreadCountAsync(long userId, CancellationToken ct = default) =>
        context.Notifications
            .AsNoTracking()
            .CountAsync(n => n.UserId == userId && !n.IsRead, ct);

    public async Task MarkReadAsync(long notificationId, long userId, CancellationToken ct = default)
    {
        var notification = await context.Notifications
            .FirstOrDefaultAsync(n => n.Id == notificationId && n.UserId == userId, ct)
            ?? throw new NotFoundException("Notification not found.");

        if (notification.IsRead)
            return;

        notification.IsRead = true;
        await context.SaveChangesAsync(ct);
    }
}
