param(
    [string[]]$GradleTasks = @("assembleDebug")
)

$ErrorActionPreference = "Stop"

$workspaceRoot = Split-Path -Parent $PSScriptRoot
$junctionPath = "D:\codex_ascii"
$jdkHome = Join-Path $workspaceRoot "tools\jdk17\jdk-17.0.18+8"
$androidProjectPath = Join-Path $junctionPath "lan-clipboard-android"

if (!(Test-Path $jdkHome)) {
    throw "Missing portable JDK at $jdkHome"
}

if (!(Test-Path $junctionPath)) {
    cmd /c "mklink /J `"$junctionPath`" `"$workspaceRoot`""
}

$env:JAVA_HOME = $jdkHome
$env:ANDROID_SDK_ROOT = "C:\Users\Administrator\AppData\Local\Android\Sdk"

$normalizedTasks = @(
    $GradleTasks |
        ForEach-Object { $_ -split "," } |
        ForEach-Object { $_.Trim() } |
        Where-Object { $_ }
)

& gradle -p $androidProjectPath @normalizedTasks
