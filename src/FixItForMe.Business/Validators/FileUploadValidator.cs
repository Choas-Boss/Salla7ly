using FixItForMe.Business.Options;
using FluentValidation;
using Microsoft.Extensions.Options;

public record FileUpload(string FileName, string ContentType, long Length, Stream Content);

public class FileUploadValidator : AbstractValidator<FileUpload>
{
    private static readonly Dictionary<string, string> Allowed = new()
        { [".jpg"] = "image/jpeg", [".jpeg"] = "image/jpeg", [".png"] = "image/png", [".pdf"] = "application/pdf" };

    public FileUploadValidator(IOptions<FileStorageOptions> opt)
    {
        RuleFor(x => x.Length)
            .GreaterThan(0)
            .WithMessage("File is empty.")
            .LessThanOrEqualTo(opt.Value.MaxFileBytes)
            .WithMessage("File is too large.");

        RuleFor(x => x.FileName)
            .Must(n => Allowed.ContainsKey(Path.GetExtension(n).ToLowerInvariant()))
            .WithMessage("Only jpg, png, pdf are allowed.");

        RuleFor(x => x)
            .Must(f => Allowed.TryGetValue(Path.GetExtension(f.FileName).ToLowerInvariant(), out var ct) 
                && string.Equals(ct, f.ContentType, StringComparison.OrdinalIgnoreCase))
            .WithMessage("Content-Type does not match the file extension.")
            .WithName("ContentType");

        RuleFor(x => x)
            .Must(HasValidSignature)
            .WithMessage("File content does not match its type.")
            .WithName("Content");
    }

    private static bool HasValidSignature(FileUpload f)
    {
        if (!f.Content.CanSeek)
            return false;

        Span<byte> h = stackalloc byte[4];
        f.Content.Position = 0;

        var read = f.Content.Read(h);
        f.Content.Position = 0;

        if (read < 4)
            return false;

        return Path.GetExtension(f.FileName).ToLowerInvariant() switch
        {
            ".jpg" or ".jpeg" => h[0] == 0xFF && h[1] == 0xD8 && h[2] == 0xFF,
            ".png" => h[0] == 0x89 && h[1] == 0x50 && h[2] == 0x4E && h[3] == 0x47,
            ".pdf" => h[0] == 0x25 && h[1] == 0x50 && h[2] == 0x44 && h[3] == 0x46,
            _ => false
        };
    }
}