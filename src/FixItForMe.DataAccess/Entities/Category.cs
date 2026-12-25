namespace FixItForMe.DataAccess.Entities;

public class Category
{
    public long Id { get; set; }
    public string Slug { get; set; } = "";
    public string NameEn { get; set; } = "";
    public string NameAr { get; set; } = "";
    public bool RequiresLicense { get; set; }
    public bool IsActive { get; set; } = true;
}
