using FixItForMe.Business.Exceptions;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Api.Middleware;

public class ExceptionMiddleware(RequestDelegate next, ILogger<ExceptionMiddleware> logger)
{
    public async Task InvokeAsync(HttpContext context)
    {
        try
        {
            await next(context);
        }
        catch (Exception ex)
        {
            var (status, title) = ex switch
            {
                UnauthorizedException => (401, "Unauthorized"),
                NotFoundException      => (404, "Not Found"),
                ForbiddenException     => (403, "Forbidden"),
                AppValidationException => (400, "Validation Error"),
                BusinessRuleException  => (422, "Business Rule Violation"),
                ConflictException or DbUpdateConcurrencyException => (409, "Conflict"),
                _                      => (500, "Server Error")
            };

            if (status == 500) logger.LogError(ex, "Unhandled exception");

            context.Response.StatusCode = status;
            await context.Response.WriteAsJsonAsync(new ProblemDetails
            {
                Status = status,
                Title = title,
                Detail = status == 500 ? "Something went wrong." : ex.Message
            });
        }
    }
}
