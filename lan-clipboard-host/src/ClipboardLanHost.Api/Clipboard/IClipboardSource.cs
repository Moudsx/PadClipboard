namespace ClipboardLanHost.Api.Clipboard;

public interface IClipboardSource
{
    Task<ClipboardSnapshot?> ReadAsync(CancellationToken cancellationToken);
}
