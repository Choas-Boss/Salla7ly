namespace FixItForMe.Business.Options;

public class FileStorageOptions
{
    public string RootPath { get; set; } = "storage";
    public long MaxFileBytes { get; set; } = 5 * 1024 * 1024;
}