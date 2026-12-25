using System.Security.Claims;
using FixItForMe.Business.Exceptions;
using FixItForMe.Contracts.Enums;

namespace FixItForMe.Api.Auth;

public class CurrentUser(IHttpContextAccessor accessor) : ICurrentUser
{
    private ClaimsPrincipal? P => accessor.HttpContext?.User;
    public bool IsAuthenticated => P?.Identity?.IsAuthenticated == true;
    public long? UserId => long.TryParse(P?.FindFirstValue("sub"), out var id) ? id : null;
    public UserRole? Role => Enum.TryParse<UserRole>(P?.FindFirstValue("role"), out var r) ? r : null;
    public long RequiredUserId => UserId ?? throw new UnauthorizedException();
}
