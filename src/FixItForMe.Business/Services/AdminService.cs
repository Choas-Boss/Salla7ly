using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Mappings;
using FixItForMe.Contracts.Common;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using Microsoft.EntityFrameworkCore;
using FixItForMe.Business.Interfaces;

public class AdminService(ICurrentUser me, IGenericRepository<User> users, IGenericRepository<VerificationDocument> docs, IGenericRepository<TechnicianProfile> profiles, IFileStorageService storage, ITokenService tokens, ITechnicianService technicians, IUnitOfWork uow) : IAdminService
{
    public async Task<PagedResult<AdminDocumentQueueItemDto>> GetPendingDocumentsAsync(PaginationQuery q, CancellationToken ct)
    {
        var query = docs.Query().Where(d => d.Status == DocumentStatus.Pending);
        var total = await query.CountAsync(ct);

        var items = await query
            .OrderBy(d => d.SubmittedAt)
            .Skip((q.Page - 1) * q.PageSize)
            .Take(q.PageSize)
            .Select(d => new AdminDocumentQueueItemDto(
                d.Id,
                d.TechnicianId,
                d.Technician.User.FullName,
                d.DocType,
                d.CategoryId,
                d.Status,
                d.SubmittedAt))
            .ToListAsync(ct);

        return new(items, total, q.Page, q.PageSize);
    }

    public async Task<(Stream, string)> OpenDocumentAsync(long id, CancellationToken ct)
    {
        var d = await docs.Query()
            .FirstOrDefaultAsync(x => x.Id == id, ct)
                ?? throw new NotFoundException("Document not found.");

        var type = Path.GetExtension(d.StorageKey).ToLowerInvariant() switch
        {
            ".png" => "image/png",
            ".pdf" => "application/pdf",
            _ => "image/jpeg"
        };

        return (storage.OpenRead(d.StorageKey), type);
    }

    public async Task<VerificationDocumentDto> ReviewDocumentAsync(long id, ReviewDocumentDto dto, CancellationToken ct)
    {
        var d = await docs.Query().FirstOrDefaultAsync(x => x.Id == id, ct) ?? throw new NotFoundException("Document not found.");

        if (d.Status != DocumentStatus.Pending)
            throw new ConflictException("Document was already reviewed.");

        if (!dto.Approve && string.IsNullOrWhiteSpace(dto.RejectionReason))
            throw new AppValidationException("Rejection reason is required.");

        d.Status = dto.Approve ? DocumentStatus.Approved : DocumentStatus.Rejected;
        d.RejectionReason = dto.Approve ? null : dto.RejectionReason!.Trim();
        d.ReviewedById = me.RequiredUserId;
        d.ReviewedAt = DateTimeOffset.UtcNow;

        await uow.SaveChangesAsync(ct);

        return d.ToDto();
    }

    public async Task<TechnicianProfileDto> SetVerificationStatusAsync(long techId, SetVerificationStatusDto dto, CancellationToken ct)
    {
        if (dto.Status is VerificationStatus.Unverified or VerificationStatus.Pending)
            throw new AppValidationException("Admin can only set Verified, Rejected or Suspended.");

        if (dto.Status != VerificationStatus.Verified && string.IsNullOrWhiteSpace(dto.Reason))
            throw new AppValidationException("Reason is required.");

        var p = await profiles.Query()
            .Include(x => x.Categories)
            .Include(x => x.Documents)
            .FirstOrDefaultAsync(x => x.UserId == techId, ct)
                ?? throw new NotFoundException("Technician not found.");

        if (dto.Status == VerificationStatus.Verified)
        {
            var missing = new List<string>();

            if (!p.Documents.Any(d => d.DocType == DocumentType.IdCard && d.Status == DocumentStatus.Approved))
                missing.Add("approved ID card");

            if (!p.Documents.Any(
                d => d.DocType is DocumentType.Certificate or DocumentType.ExperienceProof
                    && d.Status == DocumentStatus.Approved))
                missing.Add("approved certificate or experience proof");

            if (p.Categories.Count == 0)
                missing.Add("at least one category");

            if (missing.Count > 0)
                throw new BusinessRuleException(
                    "Cannot verify. Missing: " + string.Join(", ", missing));
        }

        p.VerificationStatus = dto.Status;
        p.StatusReason = dto.Status == VerificationStatus.Verified ? null : dto.Reason!.Trim();
        p.VerifiedAt = dto.Status == VerificationStatus.Verified
            ? DateTimeOffset.UtcNow
            : null;

        p.VerifiedById = dto.Status == VerificationStatus.Verified
            ? me.RequiredUserId
            : null;

        await uow.SaveChangesAsync(ct);

        return await technicians.GetProfileAsync(techId, ct);
    }

    public async Task<PagedResult<AdminUserDto>> GetUsersAsync(UserRole? role, AccountStatus? status, PaginationQuery q, CancellationToken ct)
    {
        var query = users.Query();

        if (role != null)
            query = query.Where(u => u.Role == role);

        if (status != null)
            query = query.Where(u => u.Status == status);

        var total = await query.CountAsync(ct);
        var items = await query
            .OrderByDescending(u => u.CreatedAt)
            .Skip((q.Page - 1) * q.PageSize)
            .Take(q.PageSize)
            .Select(u => new AdminUserDto(
                u.Id,
                u.FullName,
                u.PhoneE164,
                u.Role,
                u.Status,
                u.CreatedAt))
            .ToListAsync(ct);

        return new(items, total, q.Page, q.PageSize);
    }

    public async Task SetAccountStatusAsync(long userId, SetAccountStatusDto dto, CancellationToken ct)
    {
        if (userId == me.RequiredUserId)
            throw new BusinessRuleException("You cannot change your own account status.");

        var u = await users.Query()
            .FirstOrDefaultAsync(x => x.Id == userId, ct)
                ?? throw new NotFoundException("User not found.");

        if (u.Role == UserRole.Admin)
            throw new ForbiddenException("Admin accounts cannot be modified here.");

        u.Status = dto.Status;

        await uow.SaveChangesAsync(ct);

        if (dto.Status != AccountStatus.Active)
            await tokens.RevokeAllAsync(userId, ct);
    }
}
