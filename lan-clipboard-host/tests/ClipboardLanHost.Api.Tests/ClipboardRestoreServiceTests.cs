using ClipboardLanHost.Api.Clipboard;
using ClipboardLanHost.Api.Storage;

namespace ClipboardLanHost.Api.Tests;

public class ClipboardRestoreServiceTests
{
    [Fact]
    public async Task RestoreAsync_ShouldWriteSelectedEntryToClipboard()
    {
        var store = new ClipboardHistoryStore();
        var entry = new ClipboardEntry(
            "1",
            ClipboardContentType.Text,
            "hello",
            "hello",
            "hello",
            null,
            null,
            null,
            DateTimeOffset.UtcNow);
        store.Add(entry);
        var writer = new FakeClipboardWriter();
        var service = new ClipboardRestoreService(store, writer);

        var restored = await service.RestoreAsync("1", CancellationToken.None);

        Assert.True(restored);
        Assert.Same(entry, writer.LastEntry);
    }

    [Fact]
    public async Task RestoreAsync_ShouldReturnFalse_WhenEntryIsMissing()
    {
        var service = new ClipboardRestoreService(new ClipboardHistoryStore(), new FakeClipboardWriter());

        var restored = await service.RestoreAsync("missing", CancellationToken.None);

        Assert.False(restored);
    }

    private sealed class FakeClipboardWriter : IClipboardWriter
    {
        public ClipboardEntry? LastEntry { get; private set; }

        public Task WriteAsync(ClipboardEntry entry, CancellationToken cancellationToken)
        {
            LastEntry = entry;
            return Task.CompletedTask;
        }
    }
}
