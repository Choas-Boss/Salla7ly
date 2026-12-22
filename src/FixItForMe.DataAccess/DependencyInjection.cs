// DataAccess/DependencyInjection.cs
using FixItForMe.DataAccess.Context;
using FixItForMe.DataAccess.Repositories;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;

namespace FixItForMe.DataAccess;

public static class DependencyInjection
{
    public static IServiceCollection AddDataAccess(this IServiceCollection s, IConfiguration cfg)
    {
        s.AddDbContext<AppDbContext>(o => o.UseSqlServer(cfg.GetConnectionString("Default")));
        s.AddScoped(typeof(IGenericRepository<>), typeof(GenericRepository<>));
        s.AddScoped<IUnitOfWork, UnitOfWork>();
        s.AddScoped<IRepairRequestRepository, RepairRequestRepository>();
        s.AddScoped<IReviewRepository, ReviewRepository>();
        return s;
    }
}
