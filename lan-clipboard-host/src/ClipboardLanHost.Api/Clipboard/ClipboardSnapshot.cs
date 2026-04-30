using System.Security.Cryptography;
using System.Text;

namespace ClipboardLanHost.Api.Clipboard;

public sealed record ClipboardSnapshot(
    string? PlainText,
    string? HtmlText,
    byte[]? ImageBytes,
    string? ImageExtension)
{
    public bool HasMeaningfulContent =>
        ImageBytes is { Length: > 0 } ||
        !string.IsNullOrWhiteSpace(HtmlText) ||
        !string.IsNullOrWhiteSpace(PlainText);

    public string GetFingerprint()
    {
        if (ImageBytes is { Length: > 0 })
        {
            return Convert.ToHexString(SHA256.HashData(ImageBytes));
        }

        var content = HtmlText ?? PlainText ?? string.Empty;
        var bytes = Encoding.UTF8.GetBytes(content);
        return Convert.ToHexString(SHA256.HashData(bytes));
    }
}
