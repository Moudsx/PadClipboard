using ClipboardLanHost.Api.Clipboard;

namespace ClipboardLanHost.Api.Contracts;

public sealed record ClipboardEntrySummaryDto(
    string Id,
    string Type,
    string Summary,
    DateTimeOffset CreatedAt)
{
    public static ClipboardEntrySummaryDto FromEntry(ClipboardEntry entry)
    {
        return new ClipboardEntrySummaryDto(
            entry.Id,
            ClipboardEntryContractMapper.GetTypeName(entry.Type),
            entry.Summary,
            entry.CreatedAt);
    }
}
