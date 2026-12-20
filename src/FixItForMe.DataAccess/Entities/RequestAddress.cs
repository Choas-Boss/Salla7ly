namespace FixItForMe.DataAccess.Entities;


public class RequestAddress
{
    public long Id { get; set; }

    public long RepairRequestId { get; set; }
    public RepairRequest RepairRequest { get; set; } = null!;

    public string Street { get; set; } = string.Empty;
    public string Building { get; set; } = string.Empty;
    public string? Floor { get; set; }
    public string? Notes { get; set; }
    public double? Latitude { get; set; }
    public double? Longitude { get; set; }
}