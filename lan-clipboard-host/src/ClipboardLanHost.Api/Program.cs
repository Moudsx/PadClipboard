using System.Text.Json.Serialization;
using ClipboardLanHost.Api.Clipboard;
using ClipboardLanHost.Api.Storage;
using Microsoft.Extensions.FileProviders;

var builder = WebApplication.CreateBuilder(args);

builder.WebHost.UseUrls("http://0.0.0.0:5337");

builder.Services.AddEndpointsApiExplorer();
builder.Services.AddResponseCompression(options =>
{
    options.EnableForHttps = true;
});
builder.Services.ConfigureHttpJsonOptions(options =>
{
    options.SerializerOptions.DefaultIgnoreCondition = JsonIgnoreCondition.WhenWritingNull;
});
builder.Services.AddRouting();
builder.Services.AddSingleton<ClipboardParser>();
builder.Services.AddSingleton<ClipboardHistoryStore>();
builder.Services.AddSingleton<ClipboardHistoryQueryService>();
builder.Services.AddSingleton<IClipboardSource, WindowsClipboardSource>();
builder.Services.AddSingleton<IClipboardWriter, WindowsClipboardWriter>();
builder.Services.AddSingleton<ClipboardRestoreService>();
builder.Services.AddSingleton(sp => new MediaCache(builder.Environment.ContentRootPath));
builder.Services.AddHostedService<ClipboardMonitorService>();

var app = builder.Build();

app.UseResponseCompression();

app.MapGet("/", () => Results.Ok(new { name = "ClipboardLanHost" }));
app.MapGet("/health", () => Results.Ok(new { status = "ok" }));
app.UseStaticFiles(new StaticFileOptions
{
    FileProvider = new PhysicalFileProvider(app.Services.GetRequiredService<MediaCache>().MediaDirectory),
    RequestPath = "/media"
});

app.MapGet("/api/history", (ClipboardHistoryQueryService queryService) =>
{
    return Results.Ok(queryService.GetHistory());
});

app.MapGet("/api/history/{id}", (string id, ClipboardHistoryQueryService queryService) =>
{
    var entry = queryService.GetEntry(id);
    return entry is null ? Results.NotFound() : Results.Ok(entry);
});

app.MapPost("/api/history/{id}/restore", async (string id, ClipboardRestoreService restoreService, CancellationToken cancellationToken) =>
{
    var restored = await restoreService.RestoreAsync(id, cancellationToken);
    return restored ? Results.NoContent() : Results.NotFound();
});

app.MapDelete("/api/history/{id}", (string id, ClipboardHistoryStore store) =>
{
    return store.Remove(id) ? Results.NoContent() : Results.NotFound();
});

app.MapDelete("/api/history", (ClipboardHistoryStore store) =>
{
    store.Clear();
    return Results.NoContent();
});

app.Run();

public partial class Program;
