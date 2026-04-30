using System.Windows.Forms;
using WinClipboard = System.Windows.Forms.Clipboard;

namespace ClipboardLanHost.Api.Clipboard;

public sealed class WindowsClipboardSource : IClipboardSource
{
    public Task<ClipboardSnapshot?> ReadAsync(CancellationToken cancellationToken)
    {
        var completionSource = new TaskCompletionSource<ClipboardSnapshot?>();

        var thread = new Thread(() =>
        {
            try
            {
                completionSource.SetResult(ReadSnapshot());
            }
            catch
            {
                completionSource.SetResult(null);
            }
        });

        thread.SetApartmentState(ApartmentState.STA);
        thread.Start();

        return completionSource.Task;
    }

    private static ClipboardSnapshot? ReadSnapshot()
    {
        var dataObject = WinClipboard.GetDataObject();
        return dataObject is null ? null : ClipboardDataMapper.CreateSnapshot(dataObject);
    }
}
