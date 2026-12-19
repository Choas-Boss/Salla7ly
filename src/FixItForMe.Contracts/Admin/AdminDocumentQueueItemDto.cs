using FixItForMe.Contracts.Enums;

public record AdminDocumentQueueItemDto(long Id, long TechnicianId, string TechnicianName, DocumentType DocType, long? CategoryId, DocumentStatus Status, DateTimeOffset SubmittedAt);
