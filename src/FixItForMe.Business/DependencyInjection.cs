using FixItForMe.Business.Infrastructure;
using FixItForMe.Business.Options;
using FixItForMe.Business.Validators;
using FluentValidation;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using FixItForMe.Business.Interfaces;
using FixItForMe.Business.Services;

namespace FixItForMe.Business;

public static class DependencyInjection
{
    public static IServiceCollection AddBusiness(this IServiceCollection s, IConfiguration cfg)
    {
        s.Configure<JwtOptions>(cfg.GetSection("Jwt"));
        s.Configure<OtpOptions>(cfg.GetSection("Otp"));
        s.Configure<FileStorageOptions>(cfg.GetSection("FileStorage"));

        s.AddValidatorsFromAssemblyContaining<RegisterRequestValidator>();

        s.AddScoped<IAuthService, AuthService>();
        s.AddScoped<IOtpService, OtpService>();
        s.AddScoped<ITokenService, TokenService>();
        s.AddScoped<ITechnicianService, TechnicianService>();
        s.AddScoped<IVerificationService, VerificationService>();
        s.AddScoped<IAdminService, AdminService>();
        s.AddScoped<ICatalogService, CatalogService>();
        s.AddScoped<IEmergencyService, EmergencyService>();
        s.AddScoped<IRepairRequestService, RepairRequestService>();
        s.AddScoped<IReviewService, ReviewService>();
        s.AddScoped<IOfferService, OfferService>();
        s.AddScoped<INotificationService, NotificationService>();

        s.AddSingleton<IFileStorageService, FileStorageService>();
        s.AddSingleton<ISmsSender, SmsSender>();

        return s;
    }
}