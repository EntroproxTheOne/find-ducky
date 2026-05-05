# Find Ducky

![Find Ducky logo](assets/logo.svg)

Find Ducky is a native Android signal detector for nearby Bluetooth Low Energy and Wi-Fi sources. Pick a target, point your phone around, and use the camera scanner glow, signal trend, confidence score, and strongest observed bearing to move toward stronger readings.

The app is intentionally honest about radio physics: normal BLE and Wi-Fi scans do not provide exact 3D location. Find Ducky acts like a smart hot/cold detector and semi-AR visualizer, not a fake GPS pin for radio sources.

## Features

- Scan nearby Bluetooth LE and Wi-Fi sources.
- Select one active target and switch targets anytime.
- Camera-based scanner with red/yellow/green signal glow.
- Full scanner and details scanner layouts.
- Signal smoothing, confidence scoring, and warmer/colder trend detection.
- Strongest observed bearing indicator while sweeping.
- Calibration sweep mode.
- Favorites for targets you care about.
- Test Signal mode for demoing detector behavior.
- UWB-ready screen and status layer for future precision ranging hardware.

## Requirements

- Android Studio with Android SDK installed.
- JDK 17.
- Android SDK platform 36, or edit `app/build.gradle` to use a compile SDK installed on your machine.
- A real Android phone for BLE, Wi-Fi, camera, and sensor testing.

This repo includes a small `gradlew.bat` helper that uses the locally cached Gradle 8.14 installation on the original Windows development machine. If that path does not exist for you, open the project in Android Studio and let it generate/use its normal Gradle setup.

## Build From Android Studio

1. Open Android Studio.
2. Choose **Open** and select this repository folder.
3. Let Gradle sync.
4. Connect your Android device with USB debugging enabled.
5. Select the `app` run configuration.
6. Press **Run**.

## Build From Command Line

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

Run unit tests:

```powershell
.\gradlew.bat testDebugUnitTest
```

The debug APK is produced at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Install The Debug APK

If Android platform tools are installed and `adb` is on your PATH:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

You can also install the APK manually by transferring it to your phone and opening it, if your device allows installing apps from that source.

## Permissions

Find Ducky asks for:

- Camera permission for the scanner view.
- Bluetooth scan/connect permissions for BLE discovery.
- Location and/or nearby Wi-Fi permissions because Android treats Bluetooth and Wi-Fi scans as location-sensitive.

## Current Limitations

- BLE and Wi-Fi detector mode reports confidence, trend, and strongest observed bearing. It does not claim exact source location.
- Wi-Fi scan updates can be slower because Android throttles Wi-Fi scanning.
- UWB precision ranging is not active yet. It needs compatible UWB tags/devices and a proper ranging implementation.
- Background scanning is not included in this build.

## Project Structure

```text
app/src/main/java/com/findducky/
  MainActivity.java              Main app UI and scanner flow
  camera/CameraPreview.java      Camera2 preview surface
  scanner/                       BLE, Wi-Fi, simulated source, repository
  signal/                        Signal smoothing, zones, guidance
  ui/                            Overlay and source list UI
  uwb/                           UWB-ready status layer
```

## License

MIT. See [LICENSE](LICENSE).

