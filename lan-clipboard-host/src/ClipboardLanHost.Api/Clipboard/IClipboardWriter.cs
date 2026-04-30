namespace ClipboardLanHost.Api.Clipboard;

public interface IClipboardWriter
{
    Task WriteAsync(ClipboardEntry entry, CancellationToken cancellationToken);
}
