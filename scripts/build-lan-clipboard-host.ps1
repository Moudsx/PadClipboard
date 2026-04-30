param(
    [string]$Configuration = "Release",
    [string]$RuntimeIdentifier = "win-x64"
)

$ErrorActionPreference = "Stop"

$workspaceRoot = Split-Path -Parent $PSScriptRoot
$projectPath = Join-Path $workspaceRoot "lan-clipboard-host\src\ClipboardLanHost.Api\ClipboardLanHost.Api.csproj"
$releaseRoot = Join-Path $workspaceRoot "release\lan-clipboard-host"
$publishRoot = Join-Path $releaseRoot $RuntimeIdentifier
$zipPath = Join-Path $releaseRoot "lan-clipboard-host-$RuntimeIdentifier.zip"
$exePath = Join-Path $publishRoot "ClipboardLanHost.Api.exe"
$launcherPath = Join-Path $releaseRoot "Launch LAN Clipboard Host.vbs"

if (Test-Path -LiteralPath $publishRoot) {
    Remove-Item -LiteralPath $publishRoot -Recurse -Force
}

New-Item -ItemType Directory -Path $publishRoot -Force | Out-Null

dotnet publish $projectPath `
    -c $Configuration `
    -r $RuntimeIdentifier `
    --self-contained true `
    /p:PublishSingleFile=true `
    /p:EnableCompressionInSingleFile=true `
    /p:IncludeNativeLibrariesForSelfExtract=true `
    -o $publishRoot

if ($LASTEXITCODE -ne 0) {
    throw "dotnet publish failed with exit code $LASTEXITCODE."
}

if (!(Test-Path -LiteralPath $exePath)) {
    throw "Publish completed, but $exePath was not found."
}

if (Test-Path -LiteralPath $zipPath) {
    Remove-Item -LiteralPath $zipPath -Force
}

Compress-Archive -Path (Join-Path $publishRoot '*') -DestinationPath $zipPath

$launcherBody = @"
Set shell = CreateObject("WScript.Shell")
shell.Run Chr(34) & "$exePath" & Chr(34), 0, False
"@

Set-Content -LiteralPath $launcherPath -Value $launcherBody -Encoding Unicode

Write-Host "Published host to:" $publishRoot
Write-Host "Created zip package:" $zipPath
Write-Host "Created hidden launcher:" $launcherPath
