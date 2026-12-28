namespace Contracts.Requests;

public class OpenRequestFeedItemDto
{
    public long Id { get; set; }
    public string Title { get; set; } = "";
    public long CityId { get; set; }
    public string CityNameEn { get; set; } = "";
    public long CategoryId { get; set; }
    public string CategoryNameEn { get; set; } = "";
    public string Description { get; set; } = "";
    public bool IsEmergency { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public double? Latitude { get; set; }
    public double? Longitude { get; set; }
}
