namespace Contracts.Requests;

public class CreateRepairRequestDto
{
    public long CityId { get; set; }
    public long CategoryId { get; set; }
    public string Description { get; set; } = string.Empty;
    public bool IsEmergency { get; set; }
    public int? HazardTypeId { get; set; }          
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