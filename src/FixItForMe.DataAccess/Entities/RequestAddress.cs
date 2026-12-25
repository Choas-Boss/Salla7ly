
namespace FixItForMe.DataAccess.Entities;

public class RequestAddress
{
    public long Id { get; set; }

    public long RequestId { get; set; }
    public RepairRequest Request { get; set; } = null!;

    public string Street { get; set; } = string.Empty;
    public string Building { get; set; } = string.Empty;
    public string? Floor { get; set; }
    public string? Notes { get; set; }

    public string Details { get; set; } = string.Empty;

    public double? Latitude { get; set; }
    public double? Longitude { get; set; }
}
