using FixItForMe.Contracts.Enums;

public interface IVerificationService
{
    Task<VerificationDocumentDto> UploadAsync(DocumentType type, long? categoryId, FileUpload file, CancellationToken ct);
    Task<IReadOnlyList<VerificationDocumentDto>> ListMineAsync(CancellationToken ct);
}
