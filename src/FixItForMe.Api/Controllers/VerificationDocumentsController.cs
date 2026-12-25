using System.ComponentModel.DataAnnotations;
using FixItForMe.Api.Auth;
using FixItForMe.Contracts.Enums;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace FixItForMe.Api.Controllers;

[ApiController]
[Route("api/technician/documents")]
[Authorize(Policy = AuthorizationPolicies.TechnicianOnly)]
public class VerificationDocumentsController(
    IVerificationService svc) : ControllerBase
{
    [HttpPost]
    [Consumes("multipart/form-data")]
    [RequestSizeLimit(6_000_000)]
    public async Task<ActionResult<VerificationDocumentDto>> Upload([FromForm] UploadDocumentForm f, CancellationToken ct)
    {
        await using var stream = f.File.OpenReadStream();

        var dto = await svc.UploadAsync(
            f.DocumentType,
            f.CategoryId,
            new FileUpload(
                f.File.FileName,
                f.File.ContentType,
                f.File.Length,
                stream
            ),
            ct
        );

        return StatusCode(201, dto);
    }


    [HttpGet]
    public async Task<IReadOnlyList<VerificationDocumentDto>> List(CancellationToken ct)
        => await svc.ListMineAsync(ct);
}

public class UploadDocumentForm
{
    [Required]
    public DocumentType DocumentType { get; set; }

    public long? CategoryId { get; set; }

    [Required]
    public IFormFile File { get; set; } = null!;
}
