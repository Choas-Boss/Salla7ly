namespace Contracts.Requests;

public class RepairRequestSummaryDto
{
    public long Id { get; set; }
    public string Status { get; set; } = string.Empty;

    public long CityId { get; set; }
    public string CityNameEn { get; set; } = string.Empty;
    public string CityNameAr { get; set; } = string.Empty;

    public long CategoryId { get; set; }
    public string CategoryNameEn { get; set; } = string.Empty;
    public string CategoryNameAr { get; set; } = string.Empty;

    public string Description { get; set; } = string.Empty;
    public bool IsEmergency { get; set; }
    public DateTime CreatedAt { get; set; }
}