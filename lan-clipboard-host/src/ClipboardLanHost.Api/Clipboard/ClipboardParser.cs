using System.Net;
using System.Text.Json;
using System.Text.RegularExpressions;
using ClipboardLanHost.Api.Storage;

namespace ClipboardLanHost.Api.Clipboard;

public sealed class ClipboardParser
{
    public ClipboardEntry ParseText(string text)
    {
        if (TryFormatJson(text, out var formattedJson))
        {
            return new ClipboardEntry(
                Guid.NewGuid().ToString(),
                ClipboardContentType.Json,
                BuildSummary(text),
                text,
                formattedJson,
                null,
                null,
                DateTimeOffset.UtcNow);
        }

        return new ClipboardEntry(
            Guid.NewGuid().ToString(),
            ClipboardContentType.Text,
            BuildSummary(text),
            text,
            text,
            null,
            null,
            DateTimeOffset.UtcNow);
    }

    public ClipboardEntry ParseSnapshot(ClipboardSnapshot snapshot, MediaCache mediaCache)
    {
        if (snapshot.ImageBytes is { Length: > 0 })
        {
            var imageUrl = mediaCache.SaveImage(snapshot.ImageBytes, snapshot.ImageExtension ?? ".png");

            return new ClipboardEntry(
                Guid.NewGuid().ToString(),
                ClipboardContentType.Image,
                "Clipboard image",
                null,
                null,
                imageUrl,
                null,
                DateTimeOffset.UtcNow);
        }

        if (!string.IsNullOrWhiteSpace(snapshot.HtmlText))
        {
            var plainText = snapshot.PlainText ?? ExtractTextFromHtml(snapshot.HtmlText);

            return new ClipboardEntry(
                Guid.NewGuid().ToString(),
                ClipboardContentType.RichText,
                BuildSummary(plainText),
                plainText,
                plainText,
                null,
                BuildRichTextBlocks(plainText),
                snapshot.HtmlText,
                DateTimeOffset.UtcNow);
        }

        return ParseText(snapshot.PlainText ?? string.Empty);
    }

    private static bool TryFormatJson(string text, out string formatted)
    {
        try
        {
            using var document = JsonDocument.Parse(text);
            formatted = JsonSerializer.Serialize(
                document.RootElement,
                new JsonSerializerOptions
                {
                    WriteIndented = true
                });
            return true;
        }
        catch (JsonException)
        {
            formatted = string.Empty;
            return false;
        }
    }

    private static string BuildSummary(string text)
    {
        const int summaryLimit = 40;
        var singleLine = text.ReplaceLineEndings(" ").Trim();

        if (singleLine.Length <= summaryLimit)
        {
            return singleLine;
        }

        return $"{singleLine[..summaryLimit]}...";
    }

    private static string ExtractTextFromHtml(string html)
    {
        return WebUtility.HtmlDecode(Regex.Replace(html, "<.*?>", string.Empty)).Trim();
    }

    private static IReadOnlyList<RichTextBlock> BuildRichTextBlocks(string plainText)
    {
        return plainText
            .Split(Environment.NewLine, StringSplitOptions.RemoveEmptyEntries | StringSplitOptions.TrimEntries)
            .DefaultIfEmpty(plainText)
            .Select(line => new RichTextBlock("paragraph", line))
            .ToList();
    }
}
