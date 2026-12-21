using FixItForMe.Contracts.Enums;

public record VerificationDocumentDto(long Id, DocumentType DocType, long? CategoryId, DocumentStatus Status, string? RejectionReason, DateTimeOffset SubmittedAt, DateTimeOffset? ReviewedAt);