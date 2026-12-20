namespace Contracts.Requests;

public class CreateRepairRequestDto
{
    public int CityId { get; set; }
    public int CategoryId { get; set; }
    public string Description { get; set; } = string.Empty;
    public bool IsEmergency { get; set; }
    public int? HazardTypeId { get; set; }          // مطلوب لو IsEmergency = true
    public RequestAddressDto Address { get; set; } = new();
}

public class RequestAddressDto
{
    public string Street { get; set; } = string.Empty;
    public string Building { get; set; } = string.Empty;
    public string? Floor { get; set; }
    public string? Notes { get; set; }
    public double? Latitude { get; set; }
    public double? Longitude { get; set; }
}