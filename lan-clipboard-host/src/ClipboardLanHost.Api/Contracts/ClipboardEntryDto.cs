using ClipboardLanHost.Api.Clipboard;

namespace ClipboardLanHost.Api.Contracts;

public sealed record ClipboardEntryDto(
    string Id,
    string Type,
    string Summary,
    string? PlainText,
    string? FormattedText,
    string? ImageUrl,
    IReadOnlyList<RichTextBlock>? RichBlocks,
    DateTimeOffset CreatedAt)
{
    public static ClipboardEntryDto FromEntry(ClipboardEntry entry)
    {
        return new ClipboardEntryDto(
            entry.Id,
            ClipboardEntryContractMapper.GetTypeName(entry.Type),
            entry.Summary,
            entry.PlainText,
            entry.FormattedText,
            entry.ImagePath,
            entry.RichBlocks,
            entry.CreatedAt);
    }
}
