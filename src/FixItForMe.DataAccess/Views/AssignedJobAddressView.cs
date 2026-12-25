namespace FixItForMe.DataAccess.Views;

public class AssignedJobAddressView
{
    public long RequestId { get; set; }
    public string Street { get; set; } = string.Empty;
    public string Details { get; set; } = string.Empty;
    public double? Latitude { get; set; }
    public double? Longitude { get; set; }
    public long TechnicianUserId { get; set; }
}