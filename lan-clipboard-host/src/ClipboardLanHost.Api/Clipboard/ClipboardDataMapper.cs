using System.Drawing;
using System.Drawing.Imaging;
using System.Net;
using System.Text.RegularExpressions;
using System.Windows.Forms;

namespace ClipboardLanHost.Api.Clipboard;

public static class ClipboardDataMapper
{
    private static readonly string[] PreferredImageFormats = ["PNG", "image/png"];
    private static readonly string[] ImageFileExtensions = [".png", ".jpg", ".jpeg", ".bmp", ".gif", ".webp"];

    public static ClipboardSnapshot? CreateSnapshot(IDataObject dataObject)
    {
        if (TryReadPreferredImage(dataObject, out var imageBytes, out var imageExtension))
        {
            return new ClipboardSnapshot(
                PlainText: null,
                HtmlText: null,
                ImageBytes: imageBytes,
                ImageExtension: imageExtension);
        }

        if (TryReadImageFromFileDrop(dataObject, out imageBytes, out imageExtension))
        {
            return new ClipboardSnapshot(
                PlainText: null,
                HtmlText: null,
                ImageBytes: imageBytes,
                ImageExtension: imageExtension);
        }

        if (dataObject.GetDataPresent(DataFormats.Bitmap))
        {
            using var image = dataObject.GetData(DataFormats.Bitmap) as Image;

            if (image is not null)
            {
                using var memoryStream = new MemoryStream();
                image.Save(memoryStream, ImageFormat.Png);

                return new ClipboardSnapshot(
                    PlainText: null,
                    HtmlText: null,
                    ImageBytes: memoryStream.ToArray(),
                    ImageExtension: ".png");
            }
        }

        if (dataObject.GetDataPresent(DataFormats.Html))
        {
            var html = dataObject.GetData(DataFormats.Html) as string;
            var plainText = html is null ? null : ExtractPlainTextFromHtmlClipboardPayload(html);

            if (!string.IsNullOrWhiteSpace(plainText))
            {
                return new ClipboardSnapshot(
                    PlainText: plainText,
                    HtmlText: html,
                    ImageBytes: null,
                    ImageExtension: null);
            }
        }

        var text = dataObject.GetData(DataFormats.UnicodeText) as string
            ?? dataObject.GetData(DataFormats.Text) as string;

        if (string.IsNullOrWhiteSpace(text))
        {
            return null;
        }

        return new ClipboardSnapshot(
            PlainText: text,
            HtmlText: null,
            ImageBytes: null,
            ImageExtension: null);
    }

    private static bool TryReadPreferredImage(
        IDataObject dataObject,
        out byte[] imageBytes,
        out string imageExtension)
    {
        foreach (var format in PreferredImageFormats)
        {
            if (!dataObject.GetDataPresent(format))
            {
                continue;
            }

            var rawData = dataObject.GetData(format);

            if (!TryReadBytes(rawData, out imageBytes))
            {
                continue;
            }

            imageExtension = ".png";
            return true;
        }

        imageBytes = [];
        imageExtension = string.Empty;
        return false;
    }

    private static bool TryReadImageFromFileDrop(
        IDataObject dataObject,
        out byte[] imageBytes,
        out string imageExtension)
    {
        if (!dataObject.GetDataPresent(DataFormats.FileDrop)) {
            imageBytes = [];
            imageExtension = string.Empty;
            return false;
        }

        var files = dataObject.GetData(DataFormats.FileDrop) as string[];
        var imageFile = files?
            .FirstOrDefault(file =>
                File.Exists(file) &&
                ImageFileExtensions.Contains(Path.GetExtension(file), StringComparer.OrdinalIgnoreCase));

        if (string.IsNullOrWhiteSpace(imageFile))
        {
            imageBytes = [];
            imageExtension = string.Empty;
            return false;
        }

        imageBytes = File.ReadAllBytes(imageFile);
        imageExtension = Path.GetExtension(imageFile);
        return imageBytes.Length > 0;
    }

    private static bool TryReadBytes(object? rawData, out byte[] bytes)
    {
        switch (rawData)
        {
            case byte[] directBytes when directBytes.Length > 0:
                bytes = directBytes;
                return true;
            case MemoryStream memoryStream when memoryStream.Length > 0:
                bytes = memoryStream.ToArray();
                return true;
            case Stream stream when stream.CanRead:
                if (stream.CanSeek)
                {
                    stream.Position = 0;
                }

                using (var copy = new MemoryStream())
                {
                    stream.CopyTo(copy);
                    bytes = copy.ToArray();
                }

                return bytes.Length > 0;
            default:
                bytes = [];
                return false;
        }
    }

    private static string ExtractPlainTextFromHtmlClipboardPayload(string htmlPayload)
    {
        var fragment = ExtractHtmlFragment(htmlPayload);
        return WebUtility.HtmlDecode(Regex.Replace(fragment, "<.*?>", string.Empty)).Trim();
    }

    private static string ExtractHtmlFragment(string htmlPayload)
    {
        if (TryParseFragmentRange(htmlPayload, out var startFragment, out var endFragment) &&
            startFragment >= 0 &&
            endFragment > startFragment &&
            endFragment <= htmlPayload.Length)
        {
            return NormalizeHtmlFragment(htmlPayload[startFragment..endFragment]);
        }

        const string fragmentStartMarker = "<!--StartFragment-->";
        const string fragmentEndMarker = "<!--EndFragment-->";
        var markerStart = htmlPayload.IndexOf(fragmentStartMarker, StringComparison.OrdinalIgnoreCase);
        var markerEnd = htmlPayload.IndexOf(fragmentEndMarker, StringComparison.OrdinalIgnoreCase);

        if (markerStart >= 0 && markerEnd > markerStart)
        {
            var start = markerStart + fragmentStartMarker.Length;
            return NormalizeHtmlFragment(htmlPayload[start..markerEnd]);
        }

        return NormalizeHtmlFragment(htmlPayload);
    }

    private static bool TryParseFragmentRange(string htmlPayload, out int startFragment, out int endFragment)
    {
        startFragment = 0;
        endFragment = 0;

        var startMatch = Regex.Match(htmlPayload, @"StartFragment:(\d+)", RegexOptions.IgnoreCase);
        var endMatch = Regex.Match(htmlPayload, @"EndFragment:(\d+)", RegexOptions.IgnoreCase);

        if (!startMatch.Success || !endMatch.Success)
        {
            return false;
        }

        return int.TryParse(startMatch.Groups[1].Value, out startFragment) &&
            int.TryParse(endMatch.Groups[1].Value, out endFragment);
    }

    private static string NormalizeHtmlFragment(string fragment)
    {
        const string fragmentStartMarker = "<!--StartFragment-->";
        const string fragmentEndMarker = "<!--EndFragment-->";
        var markerStart = fragment.IndexOf(fragmentStartMarker, StringComparison.OrdinalIgnoreCase);
        var markerEnd = fragment.IndexOf(fragmentEndMarker, StringComparison.OrdinalIgnoreCase);

        if (markerStart >= 0 && markerEnd > markerStart)
        {
            var start = markerStart + fragmentStartMarker.Length;
            fragment = fragment[start..markerEnd];
        }

        return fragment.TrimStart('>', '\r', '\n');
    }
}
