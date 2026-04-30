using System.Drawing;
using System.Windows.Forms;
using ClipboardLanHost.Api.Clipboard;

namespace ClipboardLanHost.Api.Tests;

public class ClipboardDataMapperTests
{
    [Fact]
    public void CreateSnapshot_PrefersRawPngBytes_WhenClipboardContainsPngFormat()
    {
        var expectedBytes = new byte[] { 137, 80, 78, 71, 13, 10, 26, 10, 1, 2, 3 };
        var dataObject = new DataObject();
        dataObject.SetData("PNG", new MemoryStream(expectedBytes));
        dataObject.SetImage(new Bitmap(2, 2));

        var snapshot = ClipboardDataMapper.CreateSnapshot(dataObject);

        Assert.NotNull(snapshot);
        Assert.Equal(expectedBytes, snapshot.ImageBytes);
        Assert.Equal(".png", snapshot.ImageExtension);
    }

    [Fact]
    public void CreateSnapshot_FallsBackToBitmapEncoding_WhenRawPngIsUnavailable()
    {
        var dataObject = new DataObject();
        using var bitmap = new Bitmap(2, 2);
        bitmap.SetPixel(0, 0, Color.Red);
        dataObject.SetImage(bitmap);

        var snapshot = ClipboardDataMapper.CreateSnapshot(dataObject);

        Assert.NotNull(snapshot);
        Assert.NotNull(snapshot.ImageBytes);
        Assert.NotEmpty(snapshot.ImageBytes);
        Assert.Equal(".png", snapshot.ImageExtension);
    }

    [Fact]
    public void CreateSnapshot_UsesImageFileFromFileDrop_WhenDirectImageFormatsAreMissing()
    {
        var tempFile = Path.Combine(Path.GetTempPath(), $"{Guid.NewGuid():N}.png");
        using (var bitmap = new Bitmap(3, 2))
        {
            bitmap.SetPixel(0, 0, Color.Blue);
            bitmap.Save(tempFile);
        }

        try
        {
            var dataObject = new DataObject();
            dataObject.SetData(DataFormats.FileDrop, new[] { tempFile });

            var snapshot = ClipboardDataMapper.CreateSnapshot(dataObject);

            Assert.NotNull(snapshot);
            Assert.NotNull(snapshot.ImageBytes);
            Assert.NotEmpty(snapshot.ImageBytes);
            Assert.Equal(".png", snapshot.ImageExtension);
        }
        finally
        {
            File.Delete(tempFile);
        }
    }

    [Fact]
    public void CreateSnapshot_ExtractsFragmentTextFromHtmlClipboardPayload()
    {
        const string htmlPayload =
            "Version:1.0\r\n" +
            "StartHTML:00000097\r\n" +
            "EndHTML:00000197\r\n" +
            "StartFragment:00000131\r\n" +
            "EndFragment:00000161\r\n" +
            "<html><body><!--StartFragment--><p>Hello <b>PadClipboard</b></p><!--EndFragment--></body></html>";

        var dataObject = new DataObject();
        dataObject.SetData(DataFormats.Html, htmlPayload);

        var snapshot = ClipboardDataMapper.CreateSnapshot(dataObject);

        Assert.NotNull(snapshot);
        Assert.Equal("Hello PadClipboard", snapshot.PlainText);
        Assert.Equal(htmlPayload, snapshot.HtmlText);
    }
}
