namespace FixItForMe.DataAccess.Entities;

public class RequestAddress
{
    public long Id { get; set; }

    public long RequestId { get; set; }
    public RepairRequest Request { get; set; } = null!;

    public string Street { get; set; } = "";
    public string Details { get; set; } = "";
    public double? Latitude { get; set; }
    public double? Longitude { get; set; }
}