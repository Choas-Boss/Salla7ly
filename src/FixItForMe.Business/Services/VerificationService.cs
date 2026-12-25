using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Mappings;
using FixItForMe.Contracts.Enums;
using FixItForMe.DataAccess.Entities;
using FixItForMe.DataAccess.Repositories;
using FluentValidation;
using Microsoft.EntityFrameworkCore;

public class VerificationService(ICurrentUser me, IGenericRepository<TechnicianProfile> profiles, IGenericRepository<VerificationDocument> docs, IGenericRepository<Category> cats, IFileStorageService storage, IValidator<FileUpload> fileValidator, IUnitOfWork uow) : IVerificationService
{
    public async Task<VerificationDocumentDto> UploadAsync(DocumentType type, long? categoryId, FileUpload file, CancellationToken ct)
    {
        await fileValidator.ValidateAndThrowAsync(file, ct);

        var p = await profiles.Query().FirstOrDefaultAsync(x => x.UserId == me.RequiredUserId, ct)
                ?? throw new NotFoundException("Technician profile not found.");

        if (p.VerificationStatus == VerificationStatus.Suspended)
            throw new BusinessRuleException("Suspended technicians cannot upload documents.");

        if (type == DocumentType.Certificate && categoryId == null)
            throw new AppValidationException("CategoryId is required for certificates.");

        if (categoryId != null && !await cats.Query().AnyAsync(c => c.Id == categoryId && c.IsActive, ct))
            throw new AppValidationException("Invalid category.");

        var key = await storage.SaveAsync(
            file.Content,
            Path.GetExtension(file.FileName),
            "verification",
            ct);

        var doc = new VerificationDocument
        {
            TechnicianId = p.UserId,
            DocType = type,
            CategoryId = categoryId,
            StorageKey = key
        };

        await docs.AddAsync(doc, ct);

        if (p.VerificationStatus is VerificationStatus.Unverified or VerificationStatus.Rejected)
        {
            p.VerificationStatus = VerificationStatus.Pending;
            p.StatusReason = null;
        }

        try
        {
            await uow.SaveChangesAsync(ct);
        }
        catch
        {
            await storage.DeleteAsync(key);
            throw;
        }


        return doc.ToDto();
    }

    public async Task<IReadOnlyList<VerificationDocumentDto>> ListMineAsync(CancellationToken ct)
        => await docs.Query()
            .Where(d => d.TechnicianId == me.RequiredUserId)
            .OrderByDescending(d => d.SubmittedAt)
            .Select(d => new VerificationDocumentDto(
                d.Id,
                d.DocType,
                d.CategoryId,
                d.Status,
                d.RejectionReason,
                d.SubmittedAt,
                d.ReviewedAt))
            .ToListAsync(ct);
}
