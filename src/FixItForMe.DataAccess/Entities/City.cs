namespace FixItForMe.DataAccess.Entities;

public class City
{
    public long Id { get; set; }
    public string NameEn { get; set; } = "";
    public string NameAr { get; set; } = "";
    public bool IsActive { get; set; } = true;

    // Geographic center used to initially center the client's map.
    public double? Latitude { get; set; }
    public double? Longitude { get; set; }
}
