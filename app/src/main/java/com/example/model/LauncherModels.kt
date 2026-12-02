package com.example.model

import android.graphics.drawable.Drawable

enum class AppCategory {
  ALL,
  COMMUNICATION,
  MEDIA,
  PRODUCTIVITY,
  TOOLS,
  GAMES,
  OTHER,
}

enum class IconShapeStyle {
  SQUIRCLE,
  CIRCLE,
  ROUNDED,
  TEARDROP,
}

enum class WallpaperOption {
  AURORA,
  DUSK,
  PRISM,
  CUSTOM,
}

enum class AccentPalette {
  CYAN,
  AMBER,
  EMERALD,
  VIOLET,
  DYNAMIC,
}

enum class DoubleTapAction {
  CONTROL_PANEL,
  SEARCH,
  FLASHLIGHT,
  NONE,
}

enum class AppLanguage {
  SW,
  EN,
}

data class InstalledApp(
  val packageName: String,
  val activityName: String,
  val label: String,
  val icon: Drawable?,
  val category: AppCategory,
  val isSystemApp: Boolean,
)

data class QuickNote(
  val id: String,
  val text: String,
  val isDone: Boolean,
  val createdAt: Long,
)

data class LauncherSettings(
  val wallpaperOption: WallpaperOption = WallpaperOption.AURORA,
  val customWallpaperUri: String? = null,
  val wallpaperDim: Float = 0.25f,
  val wallpaperBlur: Float = 0f,
  val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
  val gridColumns: Int = 4,
  val showIconLabels: Boolean = true,
  val accentPalette: AccentPalette = AccentPalette.CYAN,
  val doubleTapAction: DoubleTapAction = DoubleTapAction.CONTROL_PANEL,
  val language: AppLanguage = AppLanguage.SW,
  val pinnedPackages: List<String> = emptyList(),
  val dockPackages: List<String> = emptyList(),
  val hiddenPackages: Set<String> = emptySet(),
  val hasInitializedDefaults: Boolean = false,
)

data class ControlPanelState(
  val wifiConnected: Boolean = false,
  val wifiLabel: String = "",
  val mobileDataActive: Boolean = false,
  val bluetoothEnabled: Boolean = false,
  val bluetoothPermissionNeeded: Boolean = false,
  val airplaneModeOn: Boolean = false,
  val locationEnabled: Boolean = false,
  val flashlightOn: Boolean = false,
  val flashlightAvailable: Boolean = false,
  val brightness: Float = 0.65f,
  val hasWriteSettings: Boolean = false,
  val mediaVolume: Int = 5,
  val mediaMax: Int = 15,
  val ringVolume: Int = 5,
  val ringMax: Int = 7,
  val alarmVolume: Int = 5,
  val alarmMax: Int = 7,
  val ringerMode: Int = 2,
  val hasDndAccess: Boolean = false,
  val autoRotateOn: Boolean = true,
  val batteryPercent: Int = 100,
  val isCharging: Boolean = false,
  val batteryTempC: Float = 28.0f,
  val ramUsedGb: Float = 0f,
  val ramTotalGb: Float = 1f,
  val storageUsedGb: Float = 0f,
  val storageTotalGb: Float = 1f,
  val nextAlarmText: String? = null,
)

data class FocusTimerState(
  val totalSeconds: Int = 25 * 60,
  val remainingSeconds: Int = 25 * 60,
  val isRunning: Boolean = false,
  val presetMinutes: Int = 25,
)

enum class ControlPanelSide {
  NOTIFICATIONS,
  CONTROLS,
}

data class NotificationItem(
  val key: String,
  val packageName: String,
  val appName: String,
  val title: String,
  val text: String,
  val postTime: Long,
  val isClearable: Boolean,
  val isOngoing: Boolean,
  val appIcon: Drawable?,
  val contentIntent: android.app.PendingIntent?,
)

