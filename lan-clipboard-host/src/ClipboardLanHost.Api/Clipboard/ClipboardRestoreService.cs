using ClipboardLanHost.Api.Storage;

namespace ClipboardLanHost.Api.Clipboard;

public sealed class ClipboardRestoreService(
    ClipboardHistoryStore historyStore,
    IClipboardWriter clipboardWriter)
{
    public async Task<bool> RestoreAsync(string id, CancellationToken cancellationToken)
    {
        var entry = historyStore.GetById(id);

        if (entry is null)
        {
            return false;
        }

        await clipboardWriter.WriteAsync(entry, cancellationToken);
        return true;
    }
}
