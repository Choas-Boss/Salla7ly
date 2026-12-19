using FixItForMe.Api.Middleware;
using FixItForMe.DataAccess;
using Microsoft.EntityFrameworkCore;
using FixItForMe.Business.Services.Catalog;
using FixItForMe.Business.Services.Emergency;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddControllers();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseSqlServer(
        builder.Configuration.GetConnectionString("DefaultConnection")
    )
);

builder.Services.AddScoped<ICatalogService, CatalogService>();
builder.Services.AddScoped<IEmergencyService, EmergencyService>();


var app = builder.Build();

app.UseMiddleware<ExceptionMiddleware>();
app.UseSwagger();
app.UseSwaggerUI();
app.UseHttpsRedirection();
app.MapControllers();

app.Run();