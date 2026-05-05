# Signal Detector Design

## Goal

Build a native Android app that acts as a directional signal detector for selected nearby Bluetooth Low Energy and Wi-Fi sources. The app uses camera-based visualization and sensor-assisted sweeping to help the user find stronger signal areas without claiming exact BLE/Wi-Fi location.

## Principle

Normal BLE and Wi-Fi readings are not exact location data. The app reports signal strength, trend, confidence, and strongest observed direction or area. It does not present a precise source pin unless a future hardware mode such as UWB provides enough ranging and angle data.

## First Build Scope

- Device picker with Bluetooth and Wi-Fi tabs.
- One selected target at a time, switchable from the picker.
- Camera scanner with red/yellow/green glow feedback.
- Split/details scanner mode for testing signal graph and debug values.
- RSSI smoothing, trend detection, and confidence scoring.
- Orientation-aware scan history so the app can highlight the strongest observed sweep direction.

## Deferred For Later Confirmation

- Exact 3D source pinning.
- UWB precision tracking.
- Background scanning.
- Cloud or shared device database.
- Store-ready polish.

