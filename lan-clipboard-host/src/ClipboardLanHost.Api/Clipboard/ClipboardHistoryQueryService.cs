using ClipboardLanHost.Api.Contracts;
using ClipboardLanHost.Api.Storage;

namespace ClipboardLanHost.Api.Clipboard;

public sealed class ClipboardHistoryQueryService(ClipboardHistoryStore historyStore)
{
    public IReadOnlyList<ClipboardEntrySummaryDto> GetHistory()
    {
        return historyStore
            .GetAll()
            .Select(ClipboardEntrySummaryDto.FromEntry)
            .ToArray();
    }

    public ClipboardEntryDto? GetEntry(string id)
    {
        var entry = historyStore.GetById(id);
        return entry is null ? null : ClipboardEntryDto.FromEntry(entry);
    }
}
