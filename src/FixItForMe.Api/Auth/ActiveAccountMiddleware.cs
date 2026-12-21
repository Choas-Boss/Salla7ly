using System.Security.Claims;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Api.Auth;

public class ActiveAccountMiddleware(RequestDelegate next)
{
    public async Task InvokeAsync(HttpContext ctx, IGenericRepository<User> users)
    {
        if (ctx.User.Identity?.IsAuthenticated == true && long.TryParse(ctx.User.FindFirstValue("sub"), out var id))
        {
            var status = await users.Query()
                .Where(u => u.Id == id)
                .Select(u => (AccountStatus?)u.Status)
                .FirstOrDefaultAsync();

            if (status != AccountStatus.Active)
            {
                ctx.Response.StatusCode = status == null ? 401 : 403;
                await ctx.Response.WriteAsJsonAsync(new ProblemDetails
                    { Status = ctx.Response.StatusCode, Title = status == null ? "Unauthorized" : "Forbidden", Detail = "Account is not active." });
                return;
            }
        }

        await next(ctx);
    }
}