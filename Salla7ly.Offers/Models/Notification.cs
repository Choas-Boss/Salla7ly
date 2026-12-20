namespace Salla7ly.Offers.Models;

public class Notification
{
    public long Id { get; set; }
    public long UserId { get; set; }
    public string Type { get; set; } = "";
    public long? RequestId { get; set; }
    public long? OfferId { get; set; }
    public string Title { get; set; } = "";
    public string? Body { get; set; }
    public bool IsEmergency { get; set; } = false;
    public string Payload { get; set; } = "{}";
    public DateTimeOffset? ReadAt { get; set; }
    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.Now;
}