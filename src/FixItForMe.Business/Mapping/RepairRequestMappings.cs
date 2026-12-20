using Contracts.Requests;
using FixItForMe.DataAccess.Entities;

namespace FixItForMe.Business.Mapping;

public static class RepairRequestMappings
{
    public static RepairRequest ToEntity(
        this CreateRepairRequestDto dto,
        long clientId)
    {
        return new RepairRequest
        {
            ClientId = clientId,
            CityId = dto.CityId,
            CategoryId = dto.CategoryId,
            Description = dto.Description.Trim(),
            IsEmergency = dto.IsEmergency,
            HazardTypeId = dto.IsEmergency
                ? (long?)dto.HazardTypeId
                : null,
            Status = RequestStatus.Open,
            CreatedAt = DateTime.UtcNow,

            Address = new RequestAddress
            {
                Street = dto.Address.Street.Trim(),
                Building = dto.Address.Building.Trim(),
                Floor = dto.Address.Floor?.Trim(),
                Notes = dto.Address.Notes?.Trim(),
                Latitude = dto.Address.Latitude,
                Longitude = dto.Address.Longitude
            }
        };
    }

    public static RepairRequestDetailsDto ToDetailsDto(this RepairRequest request)
    {
        return new RepairRequestDetailsDto
        {
            Id = request.Id,
            Status = request.Status.ToString(),
            CityId = request.CityId,
            CategoryId = request.CategoryId,
            Description = request.Description,
            IsEmergency = request.IsEmergency,
            HazardTypeId = request.HazardTypeId,
            CreatedAt = request.CreatedAt,

            Address = new RequestAddressDto
            {
                Street = request.Address.Street,
                Building = request.Address.Building,
                Floor = request.Address.Floor,
                Notes = request.Address.Notes,
                Latitude = request.Address.Latitude,
                Longitude = request.Address.Longitude
            }
        };
    }
}