using ClipboardLanHost.Api.Clipboard;
using ClipboardLanHost.Api.Storage;

namespace ClipboardLanHost.Api.Tests;

public class ClipboardHistoryStoreTests
{
    [Fact]
    public void Add_ShouldKeepOnlyThirtyEntries()
    {
        var store = new ClipboardHistoryStore();

        for (var index = 0; index < 35; index++)
        {
            store.Add(new ClipboardEntry(
                Guid.NewGuid().ToString(),
                ClipboardContentType.Text,
                $"text-{index}",
                $"text-{index}",
                $"text-{index}",
                null,
                null,
                DateTimeOffset.UtcNow));
        }

        var entries = store.GetAll();

        Assert.Equal(30, entries.Count);
        Assert.DoesNotContain(entries, entry => entry.Summary == "text-0");
        Assert.Equal("text-34", entries[0].Summary);
    }
}
