using ClipboardLanHost.Api.Clipboard;

namespace ClipboardLanHost.Api.Contracts;

internal static class ClipboardEntryContractMapper
{
    public static string GetTypeName(ClipboardContentType type)
    {
        return type switch
        {
            ClipboardContentType.Json => "json",
            ClipboardContentType.RichText => "rich_text",
            ClipboardContentType.Image => "image",
            _ => "text"
        };
    }
}
