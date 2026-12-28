
using Contracts.Requests;
using FixItForMe.DataAccess.Entities;

namespace FixItForMe.Business.Mapping;

public static class RepairRequestGeographicMapping
{
    public static OpenRequestFeedItemDto ToOpenFeedItemDto(
        this RepairRequest request)
    {
        ArgumentNullException.ThrowIfNull(request);

        return new OpenRequestFeedItemDto
        {
            Id = request.Id,
            Title = request.Title,

            CityId = request.CityId,
            CityNameEn = request.City.NameEn,

            CategoryId = request.CategoryId,
            CategoryNameEn = request.Category.NameEn,

            Description = request.Description,
            IsEmergency = request.IsEmergency,
            CreatedAt = request.CreatedAt,

            Latitude = request.Address?.Latitude,
            Longitude = request.Address?.Longitude
        };
    }
}
