namespace FixItForMe.DataAccess.Entities;

public class Service
{
    public int Id { get; set; }

    public long CategoryId { get; set; }

    public Category Category { get; set; } = null!;

    public string Name { get; set; } = "";

    public string? Description { get; set; }

    public decimal? StartingPrice { get; set; }

    public bool IsEmergency { get; set; }

    public decimal EmergencyFee { get; set; }

    public int EstimatedArrivalMinutes { get; set; }
}
