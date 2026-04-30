namespace ClipboardLanHost.Api.Clipboard;

public sealed record ClipboardEntry
{
    public ClipboardEntry(
        string id,
        ClipboardContentType type,
        string summary,
        string? plainText,
        string? formattedText,
        string? imagePath,
        IReadOnlyList<RichTextBlock>? richBlocks,
        DateTimeOffset createdAt)
        : this(id, type, summary, plainText, formattedText, imagePath, richBlocks, null, createdAt)
    {
    }

    public ClipboardEntry(
        string id,
        ClipboardContentType type,
        string summary,
        string? plainText,
        string? formattedText,
        string? imagePath,
        IReadOnlyList<RichTextBlock>? richBlocks,
        string? htmlText,
        DateTimeOffset createdAt)
    {
        Id = id;
        Type = type;
        Summary = summary;
        PlainText = plainText;
        FormattedText = formattedText;
        ImagePath = imagePath;
        RichBlocks = richBlocks;
        HtmlText = htmlText;
        CreatedAt = createdAt;
    }

    public string Id { get; }

    public ClipboardContentType Type { get; }

    public string Summary { get; }

    public string? PlainText { get; }

    public string? FormattedText { get; }

    public string? ImagePath { get; }

    public IReadOnlyList<RichTextBlock>? RichBlocks { get; }

    public string? HtmlText { get; }

    public DateTimeOffset CreatedAt { get; }
}
