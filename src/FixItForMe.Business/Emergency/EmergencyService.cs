using FixItForMe.Contracts.Emergency;
using FixItForMe.DataAccess;
using Microsoft.EntityFrameworkCore;

namespace FixItForMe.Business.Services.Emergency;

public class EmergencyService(AppDbContext context) : IEmergencyService
{
    public async Task<IReadOnlyList<EmergencyServiceDto>> GetEmergencyServicesAsync()
    {
        return await context.Services
            .AsNoTracking()
            .Where(s => s.IsEmergency)
            .Select(s => new EmergencyServiceDto(
                s.Id,
                s.CategoryId,
                s.Name,
                s.EmergencyFee,
                s.EstimatedArrivalMinutes
            ))
            .ToListAsync();
    }
}