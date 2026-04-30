using ClipboardLanHost.Api.Clipboard;
using ClipboardLanHost.Api.Storage;

namespace ClipboardLanHost.Api.Tests;

public class ClipboardHistoryQueryServiceTests
{
    [Fact]
    public void GetHistory_ShouldReturnSummaryItemsOnly()
    {
        var store = new ClipboardHistoryStore();
        var createdAt = DateTimeOffset.UtcNow;
        store.Add(new ClipboardEntry(
            "1",
            ClipboardContentType.Json,
            "summary",
            "{\"name\":\"demo\"}",
            "{\n  \"name\": \"demo\"\n}",
            null,
            null,
            null,
            createdAt));
        var service = new ClipboardHistoryQueryService(store);

        var items = service.GetHistory();
        var item = Assert.Single(items);

        Assert.Equal("1", item.Id);
        Assert.Equal("json", item.Type);
        Assert.Equal("summary", item.Summary);
        Assert.Equal(createdAt, item.CreatedAt);
    }

    [Fact]
    public void GetEntry_ShouldReturnDetailedPayload()
    {
        var store = new ClipboardHistoryStore();
        store.Add(new ClipboardEntry(
            "1",
            ClipboardContentType.Text,
            "summary",
            "body",
            "body",
            null,
            null,
            null,
            DateTimeOffset.UtcNow));
        var service = new ClipboardHistoryQueryService(store);

        var item = service.GetEntry("1");

        Assert.NotNull(item);
        Assert.Equal("body", item!.PlainText);
        Assert.Equal("body", item.FormattedText);
    }
}
