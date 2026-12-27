using FixItForMe.Api.Auth;
using FixItForMe.Business.Interfaces;
using FixItForMe.Contracts.Notifications;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/notifications")]
[Authorize]
public class NotificationsController(
    INotificationService notificationService,
    ICurrentUser currentUser) : ControllerBase
{
    // Polling: the client keeps the highest id it has and asks again with afterId.
    [HttpGet]
    [ProducesResponseType<IReadOnlyList<NotificationDto>>(200)]
    [ProducesResponseType(401)]
    public async Task<ActionResult<IReadOnlyList<NotificationDto>>> Get(
        [FromQuery] long? afterId,
        [FromQuery] bool onlyUnread = false,
        CancellationToken ct = default)
        => Ok(await notificationService.GetMineAsync(
            currentUser.RequiredUserId, afterId, onlyUnread, ct));

    [HttpGet("unread-count")]
    [ProducesResponseType<int>(200)]
    [ProducesResponseType(401)]
    public async Task<ActionResult<int>> UnreadCount(CancellationToken ct)
        => Ok(await notificationService.GetUnreadCountAsync(currentUser.RequiredUserId, ct));

    [HttpPost("{id:long}/read")]
    [ProducesResponseType(204)]
    [ProducesResponseType(401)]
    [ProducesResponseType(404)]
    public async Task<IActionResult> MarkRead(long id, CancellationToken ct)
    {
        await notificationService.MarkReadAsync(id, currentUser.RequiredUserId, ct);

        return NoContent();
    }
}
