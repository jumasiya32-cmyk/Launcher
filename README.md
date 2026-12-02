# Nuru Launcher

A modern, customizable Android Home Launcher built with **Kotlin** and **Jetpack Compose (Material 3)**, featuring a split **Notifications & Control Panel**, an intelligent **App Drawer**, productivity widgets, and bilingual **Kiswahili / English** support.

## Features

- **3-Page Home Experience**
  - **Today Hub (`Dashibodi`)**: Live RAM, Storage & Battery telemetry, Frequently Used apps carousel, interactive Focus (Pomodoro) timer, and persistent Quick Notes.
  - **Home Screen (`Nyumbani`)**: Minimalist clock & next alarm hero, pinned apps grid, inline search pill, and a floating glass dock.
  - **Smart Folders (`Makundi`)**: Apps automatically grouped into Social, Media, Productivity, Tools, and Games.
- **Split Control Panel (Left = Notifications, Right = Controls)**
  - **Left Side (`Arifa`)**: Live notifications powered by `NotificationListenerService` — tap to open, dismiss individually, or clear all.
  - **Right Side (`Udhibiti`)**: Quick panels for Wi-Fi, Mobile Data, Bluetooth, real hardware Flashlight toggle, Screen Brightness slider, Media/Ring/Alarm volume mixer, Sound Mode, Auto-Rotate, Location, Airplane Mode, Battery/RAM/Storage telemetry, and Focus Timer.
  - Swipe down from the left half of Home for Notifications, or the right half for Controls (side-by-side split view on tablets/landscape).
- **App Drawer (`Programu Zote`)**
  - Instant search with inline math calculator (e.g. `25*4`), category filter chips, A–Z fast scroller, hidden apps toggle, and web search fallback.
- **Customization Studio (`Studio ya Launcher`)**
  - Curated dark wallpapers + custom gallery photo via Android Photo Picker (`PickVisualMedia`), wallpaper dim & blur sliders, multi-accent themes, icon shapes (`Squircle`, `Circle`, `Rounded`, `Teardrop`), grid density (`4x` / `5x`), double-tap gestures, and one-tap Default Launcher setup.

## Tech Stack

- **Kotlin** & **Jetpack Compose** (Material Design 3, Edge-to-Edge)
- **DataStore Preferences** for persistent launcher customization, pins, hidden apps, and notes
- **Coil** for custom wallpaper rendering
- **Android System APIs**: `PackageManager`, `NotificationListenerService`, `CameraManager` (torch), `AudioManager`, `ConnectivityManager`, `BatteryManager`, `ActivityManager`, `StatFs`

## Build & Test

```bash
gradle :app:assembleDebug
gradle :app:testDebugUnitTest
```
