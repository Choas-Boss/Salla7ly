using FixItForMe.Business.Exceptions;
using FluentValidation;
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
                NotFoundException      => (404, "Not Found"),
                UnauthorizedException  => (401, "Unauthorized"),
                ForbiddenException     => (403, "Forbidden"),
                AppValidationException or ValidationException => (400, "Validation Error"),
                BusinessRuleException  => (422, "Business Rule Violation"),
                ConflictException or DbUpdateConcurrencyException => (409, "Conflict"),
                _                      => (500, "Server Error")
            };

            if (status == 500) logger.LogError(ex, "Unhandled exception");

            var detail = ex switch
            {
                ValidationException vex => vex.Errors.FirstOrDefault()?.ErrorMessage ?? vex.Message,
                _ when status == 500 => "Something went wrong.",
                _ => ex.Message
            };

            context.Response.StatusCode = status;
            await context.Response.WriteAsJsonAsync(new ProblemDetails
            {
                Status = status,
                Title = title,
                Detail = detail
            });
        }
    }
}