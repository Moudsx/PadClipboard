# PadClipboard

PadClipboard is a LAN clipboard toolkit packaged in one repository:

- `lan-clipboard-android`: Android tablet client for browsing recent clipboard history, previewing content, and restoring selected items back to the host.
- `lan-clipboard-host`: Windows host service that watches the local clipboard and exposes clipboard history over HTTP.

This public repository also includes ready-to-use build artifacts:

- Android APK: [artifacts/PadClipboard-android-debug.apk](./artifacts/PadClipboard-android-debug.apk)
- Windows host ZIP: [artifacts/PadClipboard-host-win-x64.zip](./artifacts/PadClipboard-host-win-x64.zip)

## What It Does

- Syncs clipboard content over the local network.
- Supports plain text, JSON, rich text, and images.
- Lets the Android app preview clipboard items with a larger preview area and fullscreen image viewing.
- Preserves image quality on the host by preferring raw clipboard PNG data when available.

## Repository Layout

```text
PadClipboard/
|- artifacts/
|  |- PadClipboard-android-debug.apk
|  `- PadClipboard-host-win-x64.zip
|- lan-clipboard-android/
|- lan-clipboard-host/
`- scripts/
   |- build-lan-clipboard-android.ps1
   |- build-lan-clipboard-host.ps1
   `- run-lan-clipboard-host.ps1
```

## Quick Start

### 1. Start the Windows host

Use the packaged ZIP in `artifacts/`, or rebuild it from source:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build-lan-clipboard-host.ps1
```

To run from source:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\run-lan-clipboard-host.ps1
```

The host listens on `http://0.0.0.0:5337`.

### 2. Install the Android app

Install the APK from `artifacts/PadClipboard-android-debug.apk`, or rebuild it:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build-lan-clipboard-android.ps1
```

### 3. Connect the tablet to the host

- Make sure the tablet and Windows machine are on the same LAN.
- Open the Android app settings.
- Set the host URL to your Windows machine address, for example:

```text
http://192.168.1.100:5337/
```

## Notes

- The included Android package is a debug APK intended for direct installation and testing.
- The Windows host package is a self-contained `win-x64` ZIP.
- The Android build script uses an ASCII junction path on Windows because Gradle toolchains can break when the workspace path contains non-ASCII characters.

## Development

### Android

- Kotlin + Jetpack Compose
- Retrofit + Coil
- Unit tests via Gradle

### Host

- ASP.NET Core on `net10.0-windows`
- Windows clipboard integration via WinForms APIs
- xUnit test suite

## Validation

Current local validation used before packaging:

- `dotnet test lan-clipboard-host/ClipboardLanHost.slnx`
- `powershell -ExecutionPolicy Bypass -File .\scripts\build-lan-clipboard-android.ps1 -GradleTasks testDebugUnitTest`
- `powershell -ExecutionPolicy Bypass -File .\scripts\build-lan-clipboard-host.ps1`
