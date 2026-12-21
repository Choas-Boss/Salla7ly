namespace Contracts.Requests;

public class OpenRequestFeedItemDto
{
    public long Id { get; set; }
    public string Title { get; set; } = string.Empty;

    public long CityId { get; set; }
    public string CityNameEn { get; set; } = string.Empty;

    public long CategoryId { get; set; }
    public string CategoryNameEn { get; set; } = string.Empty;

    public string Description { get; set; } = string.Empty;
    public bool IsEmergency { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
}