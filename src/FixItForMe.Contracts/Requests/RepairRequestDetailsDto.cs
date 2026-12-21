namespace Contracts.Requests;

public class RepairRequestDetailsDto
{
    public long Id { get; set; }
    public string Status { get; set; } = string.Empty;
    public long CityId { get; set; }
    public long CategoryId { get; set; }
    public string Description { get; set; } = string.Empty;
    public bool IsEmergency { get; set; }
    public long? HazardTypeId { get; set; }
    public RequestAddressDto Address { get; set; } = new();
    public List<StatusHistoryDto> StatusHistory { get; set; } = new();
    public DateTime CreatedAt { get; set; }
}