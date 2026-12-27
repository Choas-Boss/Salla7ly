using System.Security.Claims;
using FixItForMe.Business.Exceptions;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

public abstract class AppControllerBase : ControllerBase
{
    // TEMPORARY: replace with the real CurrentUser once auth is merged,
    // and remove the X-User-Id header fallback before the demo.
    //protected long CurrentUserId()
    //{
    //    var claim = User.FindFirstValue(ClaimTypes.NameIdentifier);
    //    if (long.TryParse(claim, out var id)) return id;

    //    if (Request.Headers.TryGetValue("X-User-Id", out var header) && long.TryParse(header, out id))
    //        return id;

    //    throw new BusinessRuleException("User id is missing.");
    //}
}