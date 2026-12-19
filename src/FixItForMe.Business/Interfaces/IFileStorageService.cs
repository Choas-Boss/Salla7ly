public interface IFileStorageService
{
    Task<string> SaveAsync(Stream content, string extension, string folder, CancellationToken ct = default);
    Stream OpenRead(string storageKey);
    Task DeleteAsync(string storageKey);
}
