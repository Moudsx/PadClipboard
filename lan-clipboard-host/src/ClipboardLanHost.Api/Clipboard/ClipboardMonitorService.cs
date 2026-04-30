using ClipboardLanHost.Api.Storage;

namespace ClipboardLanHost.Api.Clipboard;

public sealed class ClipboardMonitorService(
    IClipboardSource clipboardSource,
    ClipboardParser parser,
    ClipboardHistoryStore historyStore,
    MediaCache mediaCache) : BackgroundService
{
    private string? _lastFingerprint;

    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        while (!stoppingToken.IsCancellationRequested)
        {
            await TickAsync(stoppingToken);
            await Task.Delay(TimeSpan.FromSeconds(1), stoppingToken);
        }
    }

    public async Task TickAsync(CancellationToken cancellationToken)
    {
        var snapshot = await clipboardSource.ReadAsync(cancellationToken);

        if (snapshot is null)
        {
            return;
        }

        if (!snapshot.HasMeaningfulContent)
        {
            return;
        }

        var fingerprint = snapshot.GetFingerprint();

        if (string.Equals(_lastFingerprint, fingerprint, StringComparison.Ordinal))
        {
            return;
        }

        var entry = parser.ParseSnapshot(snapshot, mediaCache);
        historyStore.Add(entry);
        _lastFingerprint = fingerprint;
    }
}
