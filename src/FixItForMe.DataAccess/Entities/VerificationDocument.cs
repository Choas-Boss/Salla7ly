using FixItForMe.Contracts.Enums;

namespace FixItForMe.DataAccess.Entities;

public class VerificationDocument
{
    public long Id { get; set; }
    public long TechnicianId { get; set; }
    public TechnicianProfile Technician { get; set; } = null!;
    public DocumentType DocType { get; set; }
    public long? CategoryId { get; set; }
    public string StorageKey { get; set; } = "";
    public DocumentStatus Status { get; set; } = DocumentStatus.Pending;
    public string? RejectionReason { get; set; }
    public long? ReviewedById { get; set; }
    public DateTimeOffset? ReviewedAt { get; set; }
    public DateTimeOffset SubmittedAt { get; set; } = DateTimeOffset.UtcNow;
}