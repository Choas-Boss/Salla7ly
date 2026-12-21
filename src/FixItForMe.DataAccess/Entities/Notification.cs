namespace FixItForMe.DataAccess.Entities;

public class Notification
{
    public long Id { get; set; }

    public long UserId { get; set; }
    public User User { get; set; } = null!;

    public long? RequestId { get; set; }          //optional 
    public RepairRequest? Request { get; set; }

    public string Title { get; set; } = "";
    public string Message { get; set; } = "";
    public bool IsRead { get; set; }

    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;
}