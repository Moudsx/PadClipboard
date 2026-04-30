using System.Drawing;
using System.Windows.Forms;
using ClipboardLanHost.Api.Storage;
using WinClipboard = System.Windows.Forms.Clipboard;

namespace ClipboardLanHost.Api.Clipboard;

public sealed class WindowsClipboardWriter(MediaCache mediaCache) : IClipboardWriter
{
    public Task WriteAsync(ClipboardEntry entry, CancellationToken cancellationToken)
    {
        cancellationToken.ThrowIfCancellationRequested();

        var completionSource = new TaskCompletionSource(TaskCreationOptions.RunContinuationsAsynchronously);

        var thread = new Thread(() =>
        {
            try
            {
                cancellationToken.ThrowIfCancellationRequested();
                Write(entry);
                completionSource.SetResult();
            }
            catch (OperationCanceledException exception)
            {
                completionSource.SetCanceled(exception.CancellationToken);
            }
            catch (Exception exception)
            {
                completionSource.SetException(exception);
            }
        });

        thread.SetApartmentState(ApartmentState.STA);
        thread.Start();

        return completionSource.Task;
    }

    private void Write(ClipboardEntry entry)
    {
        switch (entry.Type)
        {
            case ClipboardContentType.Json:
            case ClipboardContentType.Text:
                WinClipboard.SetText(entry.PlainText ?? entry.FormattedText ?? string.Empty, TextDataFormat.UnicodeText);
                break;

            case ClipboardContentType.RichText:
                WriteRichText(entry);
                break;

            case ClipboardContentType.Image:
                WriteImage(entry);
                break;

            default:
                throw new ArgumentOutOfRangeException(nameof(entry.Type), entry.Type, "Unsupported clipboard content type.");
        }
    }

    private static void WriteRichText(ClipboardEntry entry)
    {
        var dataObject = new DataObject();
        var plainText = entry.PlainText ?? string.Empty;

        dataObject.SetData(DataFormats.UnicodeText, true, plainText);
        dataObject.SetText(plainText, TextDataFormat.UnicodeText);

        if (!string.IsNullOrWhiteSpace(entry.HtmlText))
        {
            dataObject.SetData(DataFormats.Html, true, entry.HtmlText);
        }

        WinClipboard.SetDataObject(dataObject, true);
    }

    private void WriteImage(ClipboardEntry entry)
    {
        var imagePath = mediaCache.ResolveImagePath(entry.ImagePath);

        if (imagePath is null)
        {
            throw new FileNotFoundException("Clipboard image payload was not found.", entry.ImagePath);
        }

        var imageBytes = File.ReadAllBytes(imagePath);
        using var memoryStream = new MemoryStream(imageBytes);
        using var image = Image.FromStream(memoryStream);
        using var bitmap = new Bitmap(image);
        WinClipboard.SetImage(bitmap);
    }
}
