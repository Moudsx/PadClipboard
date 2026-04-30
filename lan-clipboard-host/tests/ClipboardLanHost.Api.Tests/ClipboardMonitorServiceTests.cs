using ClipboardLanHost.Api.Clipboard;
using ClipboardLanHost.Api.Storage;

namespace ClipboardLanHost.Api.Tests;

public class ClipboardMonitorServiceTests
{
    [Fact]
    public async Task TickAsync_ShouldStoreNewTextEntries()
    {
        var source = new FakeClipboardSource(
            new ClipboardSnapshot(
                PlainText: "hello world",
                HtmlText: null,
                ImageBytes: null,
                ImageExtension: null));
        var parser = new ClipboardParser();
        var store = new ClipboardHistoryStore();
        var mediaCache = new MediaCache(Path.GetTempPath());
        var monitor = new ClipboardMonitorService(source, parser, store, mediaCache);

        await monitor.TickAsync(CancellationToken.None);

        var entries = store.GetAll();

        Assert.Single(entries);
        Assert.Equal("hello world", entries[0].PlainText);
    }

    [Fact]
    public async Task TickAsync_ShouldIgnoreEmptyTextSnapshots()
    {
        var source = new FakeClipboardSource(
            new ClipboardSnapshot(
                PlainText: "",
                HtmlText: null,
                ImageBytes: null,
                ImageExtension: null));
        var parser = new ClipboardParser();
        var store = new ClipboardHistoryStore();
        var mediaCache = new MediaCache(Path.GetTempPath());
        var monitor = new ClipboardMonitorService(source, parser, store, mediaCache);

        await monitor.TickAsync(CancellationToken.None);

        Assert.Empty(store.GetAll());
    }

    private sealed class FakeClipboardSource(ClipboardSnapshot? snapshot) : IClipboardSource
    {
        public Task<ClipboardSnapshot?> ReadAsync(CancellationToken cancellationToken)
        {
            return Task.FromResult(snapshot);
        }
    }
}
