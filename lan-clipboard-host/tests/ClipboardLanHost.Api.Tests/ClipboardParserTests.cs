using ClipboardLanHost.Api.Clipboard;
using ClipboardLanHost.Api.Storage;

namespace ClipboardLanHost.Api.Tests;

public class ClipboardParserTests
{
    [Fact]
    public void ParseText_ShouldClassifyJson_WhenTextIsValidJson()
    {
        var parser = new ClipboardParser();

        var entry = parser.ParseText("{\"name\":\"demo\",\"count\":2}");

        Assert.Equal(ClipboardContentType.Json, entry.Type);
        Assert.NotNull(entry.FormattedText);
        Assert.Contains('\n', entry.FormattedText);
        Assert.Equal("{\"name\":\"demo\",\"count\":2}", entry.PlainText);
    }

    [Fact]
    public void ParseText_ShouldFallbackToPlainText_WhenJsonIsInvalid()
    {
        var parser = new ClipboardParser();

        var entry = parser.ParseText("{not-json}");

        Assert.Equal(ClipboardContentType.Text, entry.Type);
        Assert.Equal("{not-json}", entry.PlainText);
        Assert.Equal("{not-json}", entry.FormattedText);
    }

    [Fact]
    public void ParseSnapshot_ShouldPreserveHtmlForRichTextEntries()
    {
        var parser = new ClipboardParser();
        var snapshot = new ClipboardSnapshot(
            PlainText: "hello world",
            HtmlText: "<p><strong>hello</strong> world</p>",
            ImageBytes: null,
            ImageExtension: null);

        var entry = parser.ParseSnapshot(snapshot, new MediaCache(Path.GetTempPath()));

        Assert.Equal(ClipboardContentType.RichText, entry.Type);
        Assert.Equal("<p><strong>hello</strong> world</p>", entry.HtmlText);
        Assert.Equal("hello world", entry.PlainText);
    }

    [Fact]
    public void ParseSnapshot_ShouldUseReadableSummaryForImages()
    {
        var parser = new ClipboardParser();
        var snapshot = new ClipboardSnapshot(
            PlainText: null,
            HtmlText: null,
            ImageBytes: [1, 2, 3],
            ImageExtension: ".png");

        var entry = parser.ParseSnapshot(snapshot, new MediaCache(Path.GetTempPath()));

        Assert.Equal(ClipboardContentType.Image, entry.Type);
        Assert.Equal("Clipboard image", entry.Summary);
    }
}
