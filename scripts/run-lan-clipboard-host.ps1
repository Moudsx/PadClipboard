$ErrorActionPreference = "Stop"

$workspaceRoot = Split-Path -Parent $PSScriptRoot
$projectPath = Join-Path $workspaceRoot "lan-clipboard-host\src\ClipboardLanHost.Api\ClipboardLanHost.Api.csproj"

dotnet run --project $projectPath
