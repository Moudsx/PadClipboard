namespace ClipboardLanHost.Api.Storage;

public sealed class MediaCache
{
    private readonly string _mediaDirectory;
    private const string MediaRequestPathPrefix = "/media/";

    public MediaCache(string rootDirectory)
    {
        _mediaDirectory = Path.Combine(rootDirectory, "media");
        Directory.CreateDirectory(_mediaDirectory);
    }

    public string MediaDirectory => _mediaDirectory;

    public string SaveImage(byte[] bytes, string extension)
    {
        var normalizedExtension = extension.StartsWith('.') ? extension : $".{extension}";
        var fileName = $"{Guid.NewGuid():N}{normalizedExtension}";
        var fullPath = Path.Combine(_mediaDirectory, fileName);

        File.WriteAllBytes(fullPath, bytes);

        return $"{MediaRequestPathPrefix}{fileName}";
    }

    public string? ResolveImagePath(string? imageUrl)
    {
        if (string.IsNullOrWhiteSpace(imageUrl) ||
            !imageUrl.StartsWith(MediaRequestPathPrefix, StringComparison.OrdinalIgnoreCase))
        {
            return null;
        }

        var fileName = imageUrl[MediaRequestPathPrefix.Length..];

        if (string.IsNullOrWhiteSpace(fileName))
        {
            return null;
        }

        var fullPath = Path.Combine(_mediaDirectory, fileName);
        return File.Exists(fullPath) ? fullPath : null;
    }
}
