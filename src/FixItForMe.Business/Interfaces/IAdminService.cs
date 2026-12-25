using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;

public interface IAdminService
{
    Task<PagedResult<AdminDocumentQueueItemDto>> GetPendingDocumentsAsync(PaginationQuery q, CancellationToken ct);
    Task<(Stream Stream, string ContentType)> OpenDocumentAsync(long documentId, CancellationToken ct);
    Task<VerificationDocumentDto> ReviewDocumentAsync(long documentId, ReviewDocumentDto dto, CancellationToken ct);
    Task<TechnicianProfileDto> SetVerificationStatusAsync(long technicianId, SetVerificationStatusDto dto, CancellationToken ct);
    Task<PagedResult<AdminUserDto>> GetUsersAsync(UserRole? role, AccountStatus? status, PaginationQuery q, CancellationToken ct);
    Task SetAccountStatusAsync(long userId, SetAccountStatusDto dto, CancellationToken ct);
}