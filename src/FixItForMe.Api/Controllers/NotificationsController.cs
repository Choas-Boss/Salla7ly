using Microsoft.AspNetCore.Mvc;
using FixItForMe.Business.Interfaces;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/notifications")]
public class NotificationsController(INotificationService notificationService) : AppControllerBase
{
    [HttpGet]
    public async Task<IActionResult> List([FromQuery] bool unreadOnly = false) =>
        Ok(await notificationService.GetForUserAsync(CurrentUserId(), unreadOnly));

    [HttpGet("unread-count")]
    public async Task<IActionResult> UnreadCount() =>
        Ok(new { count = await notificationService.GetUnreadCountAsync(CurrentUserId()) });

    [HttpPost("{id:long}/read")]
    public async Task<IActionResult> MarkAsRead(long id)
    {
        await notificationService.MarkAsReadAsync(id, CurrentUserId());
        return NoContent();
    }

    [HttpPost("read-all")]
    public async Task<IActionResult> MarkAllAsRead()
    {
        await notificationService.MarkAllAsReadAsync(CurrentUserId());
        return NoContent();
    }
}