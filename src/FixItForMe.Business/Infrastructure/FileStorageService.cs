using FixItForMe.Business.Exceptions;
using FixItForMe.Business.Options;
using Microsoft.Extensions.Options;

namespace FixItForMe.Business.Infrastructure;

public class FileStorageService(IOptions<FileStorageOptions> opt) : IFileStorageService
{
    private string Root => Path.GetFullPath(opt.Value.RootPath);

    public async Task<string> SaveAsync(Stream content, string ext, string folder, CancellationToken ct = default)
    {
        var key = $"{folder}/{DateTime.UtcNow:yyyy/MM}/{Guid.NewGuid():N}{ext.ToLowerInvariant()}";
        var full = Resolve(key);

        Directory.CreateDirectory(Path.GetDirectoryName(full)!);

        await using var fs = File.Create(full);

        await content.CopyToAsync(fs, ct);

        return key;
    }
    public Stream OpenRead(string key)
    {
        var p = Resolve(key);
        return File.Exists(p) ?
            File.OpenRead(p) : throw new NotFoundException("File not found.");
    }
    public Task DeleteAsync(string key)
    {
        var p = Resolve(key);

        if (File.Exists(p)) File.Delete(p);
            return Task.CompletedTask;
    }

    private string Resolve(string key)
    {
        var full = Path.GetFullPath(Path.Combine(Root, key));

        if (!full.StartsWith(Root + Path.DirectorySeparatorChar, StringComparison.Ordinal))
            throw new ForbiddenException("Invalid file path.");

        return full;
    }
}