namespace FixItForMe.DataAccess.Entities;

public class Category
{
    public int Id { get; set; }

    public string Name { get; set; } = "";

    public string? IconUrl { get; set; }

    public List<Service> Services { get; set; } = [];
}
