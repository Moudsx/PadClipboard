# LAN Clipboard Tablet Android App

## Build

This project lives under a path that contains non-ASCII characters, which is known to break parts of the Android toolchain on Windows. Use the helper script from the repo root so Gradle builds through the ASCII junction:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build-lan-clipboard-android.ps1
```

Run tests with:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build-lan-clipboard-android.ps1 -GradleTasks testDebugUnitTest
```

## APK Output

Debug APK:

`lan-clipboard-android/app/build/outputs/apk/debug/app-debug.apk`
