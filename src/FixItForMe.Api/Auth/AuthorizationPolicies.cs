using FixItForMe.Contracts.Enums;
using Microsoft.AspNetCore.Authorization;

namespace FixItForMe.Api.Auth;

public static class AuthorizationPolicies
{
    public const string ClientOnly = "ClientOnly", TechnicianOnly = "TechnicianOnly", AdminOnly = "AdminOnly";
    public static void Configure(AuthorizationOptions o)
    {
        o.AddPolicy(ClientOnly,     p => p.RequireAuthenticatedUser().RequireRole(nameof(UserRole.Client)));
        o.AddPolicy(TechnicianOnly, p => p.RequireAuthenticatedUser().RequireRole(nameof(UserRole.Technician)));
        o.AddPolicy(AdminOnly,      p => p.RequireAuthenticatedUser().RequireRole(nameof(UserRole.Admin)));
    }
}
