package com.example.data

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.app.AlarmManager
import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.model.ControlPanelState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SystemControlManager(private val context: Context) {

  private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
  private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
  private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
  private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
  private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
  private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
  private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
  private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

  private var torchCameraId: String? = null
  private var isObserving = false

  private val _state = MutableStateFlow(ControlPanelState())
  val state: StateFlow<ControlPanelState> = _state.asStateFlow()

  private val torchCallback = object : CameraManager.TorchCallback() {
    override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
      if (cameraId == torchCameraId) {
        _state.update { it.copy(flashlightOn = enabled) }
      }
    }

    override fun onTorchModeUnavailable(cameraId: String) {
      if (cameraId == torchCameraId) {
        _state.update { it.copy(flashlightOn = false) }
      }
    }
  }

  private val batteryReceiver = object : BroadcastReceiver() {
    override fun onReceive(ctx: Context?, intent: Intent?) {
      if (intent != null) updateBatteryFromIntent(intent)
    }
  }

  init {
    torchCameraId = findFlashCameraId()
    _state.update { it.copy(flashlightAvailable = torchCameraId != null) }
    refresh()
  }

  fun startObserving() {
    if (isObserving) return
    isObserving = true
    runCatching {
      cameraManager?.registerTorchCallback(torchCallback, null)
    }
    runCatching {
      val sticky = context.registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
      if (sticky != null) updateBatteryFromIntent(sticky)
    }
    refresh()
  }

  fun stopObserving() {
    if (!isObserving) return
    isObserving = false
    runCatching { cameraManager?.unregisterTorchCallback(torchCallback) }
    runCatching { context.unregisterReceiver(batteryReceiver) }
  }

  fun refresh() {
    val activeNetwork = connectivityManager?.activeNetwork
    val caps = activeNetwork?.let { connectivityManager.getNetworkCapabilities(it) }
    val wifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    val cellularConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

    val airplane = runCatching {
      Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
    }.getOrDefault(false)

    val locationOn = runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        locationManager?.isLocationEnabled == true
      } else {
        @Suppress("DEPRECATION")
        Settings.Secure.getInt(context.contentResolver, Settings.Secure.LOCATION_MODE, Settings.Secure.LOCATION_MODE_OFF) != Settings.Secure.LOCATION_MODE_OFF
      }
    }.getOrDefault(false)

    val btNeedsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
      ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED

    val btEnabled = runCatching {
      if (btNeedsPermission) false else bluetoothManager?.adapter?.isEnabled == true
    }.getOrDefault(false)

    val hasWriteSettings = Settings.System.canWrite(context)
    val sysBrightness = runCatching {
      Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 165) / 255f
    }.getOrDefault(0.65f).coerceIn(0.05f, 1f)

    val autoRotate = runCatching {
      Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) == 1
    }.getOrDefault(true)

    val mediaVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 5
    val mediaMax = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
    val ringVol = audioManager?.getStreamVolume(AudioManager.STREAM_RING) ?: 5
    val ringMax = audioManager?.getStreamMaxVolume(AudioManager.STREAM_RING)?.coerceAtLeast(1) ?: 7
    val alarmVol = audioManager?.getStreamVolume(AudioManager.STREAM_ALARM) ?: 5
    val alarmMax = audioManager?.getStreamMaxVolume(AudioManager.STREAM_ALARM)?.coerceAtLeast(1) ?: 7
    val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
    val hasDnd = notificationManager?.isNotificationPolicyAccessGranted == true

    val memInfo = ActivityManager.MemoryInfo()
    activityManager?.getMemoryInfo(memInfo)
    val totalRamGb = (memInfo.totalMem.toFloat() / (1024f * 1024f * 1024f)).coerceAtLeast(0.1f)
    val availRamGb = (memInfo.availMem.toFloat() / (1024f * 1024f * 1024f))
    val usedRamGb = (totalRamGb - availRamGb).coerceAtLeast(0f)

    val statFs = StatFs(Environment.getDataDirectory().path)
    val totalStorageGb = (statFs.totalBytes.toFloat() / (1024f * 1024f * 1024f)).coerceAtLeast(0.1f)
    val availStorageGb = (statFs.availableBytes.toFloat() / (1024f * 1024f * 1024f))
    val usedStorageGb = (totalStorageGb - availStorageGb).coerceAtLeast(0f)

    val nextAlarm = runCatching {
      alarmManager?.nextAlarmClock?.triggerTime?.let { trigger ->
        SimpleDateFormat("EEE HH:mm", Locale.getDefault()).format(Date(trigger))
      }
    }.getOrNull()

    _state.update { current ->
      current.copy(
        wifiConnected = wifiConnected,
        wifiLabel = if (wifiConnected) "Wi-Fi" else "Offline",
        mobileDataActive = cellularConnected,
        bluetoothEnabled = btEnabled,
        bluetoothPermissionNeeded = btNeedsPermission,
        airplaneModeOn = airplane,
        locationEnabled = locationOn,
        hasWriteSettings = hasWriteSettings,
        brightness = if (hasWriteSettings) sysBrightness else current.brightness,
        mediaVolume = mediaVol,
        mediaMax = mediaMax,
        ringVolume = ringVol,
        ringMax = ringMax,
        alarmVolume = alarmVol,
        alarmMax = alarmMax,
        ringerMode = ringerMode,
        hasDndAccess = hasDnd,
        autoRotateOn = autoRotate,
        ramUsedGb = usedRamGb,
        ramTotalGb = totalRamGb,
        storageUsedGb = usedStorageGb,
        storageTotalGb = totalStorageGb,
        nextAlarmText = nextAlarm,
      )
    }
  }

  private fun updateBatteryFromIntent(intent: Intent) {
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
    val percent = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 280)
    _state.update {
      it.copy(
        batteryPercent = percent,
        isCharging = charging,
        batteryTempC = tempTenths / 10f,
      )
    }
  }

  fun toggleFlashlight(): Boolean {
    val id = torchCameraId ?: return false
    val nextState = !_state.value.flashlightOn
    return runCatching {
      cameraManager?.setTorchMode(id, nextState)
      _state.update { it.copy(flashlightOn = nextState) }
      true
    }.getOrDefault(false)
  }

  fun setBrightness(fraction: Float, activity: Activity?) {
    val clamped = fraction.coerceIn(0.05f, 1f)
    _state.update { it.copy(brightness = clamped) }
    activity?.window?.let { win ->
      val lp = win.attributes
      lp.screenBrightness = clamped
      win.attributes = lp
    }
    if (Settings.System.canWrite(context)) {
      runCatching {
        Settings.System.putInt(
          context.contentResolver,
          Settings.System.SCREEN_BRIGHTNESS_MODE,
          Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
        )
        Settings.System.putInt(
          context.contentResolver,
          Settings.System.SCREEN_BRIGHTNESS,
          (clamped * 255).toInt().coerceIn(10, 255),
        )
      }
    }
  }

  fun setVolume(streamType: Int, value: Int) {
    val am = audioManager ?: return
    val max = am.getStreamMaxVolume(streamType).coerceAtLeast(1)
    val safeValue = value.coerceIn(0, max)
    runCatching {
      am.setStreamVolume(streamType, safeValue, 0)
    }
    refresh()
  }

  fun cycleRingerMode() {
    val am = audioManager ?: return
    val hasDnd = notificationManager?.isNotificationPolicyAccessGranted == true
    val nextMode = when (am.ringerMode) {
      AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
      AudioManager.RINGER_MODE_VIBRATE -> if (hasDnd) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
      else -> AudioManager.RINGER_MODE_NORMAL
    }
    runCatching {
      am.ringerMode = nextMode
    }
    refresh()
  }

  fun toggleAutoRotate() {
    if (Settings.System.canWrite(context)) {
      val next = if (_state.value.autoRotateOn) 0 else 1
      runCatching {
        Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, next)
      }
      refresh()
    } else {
      openDisplaySettings()
    }
  }

  fun openWifiPanel() {
    val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      Settings.Panel.ACTION_WIFI
    } else {
      Settings.ACTION_WIFI_SETTINGS
    }
    launchSettingsAction(action, Settings.ACTION_WIFI_SETTINGS)
  }

  fun openInternetPanel() {
    val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      Settings.Panel.ACTION_INTERNET_CONNECTIVITY
    } else {
      Settings.ACTION_WIRELESS_SETTINGS
    }
    launchSettingsAction(action, Settings.ACTION_WIRELESS_SETTINGS)
  }

  fun openVolumePanel() {
    val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      Settings.Panel.ACTION_VOLUME
    } else {
      Settings.ACTION_SOUND_SETTINGS
    }
    launchSettingsAction(action, Settings.ACTION_SOUND_SETTINGS)
  }

  fun openBluetoothSettings() = launchSettingsAction(Settings.ACTION_BLUETOOTH_SETTINGS)
  fun openAirplaneSettings() = launchSettingsAction(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
  fun openLocationSettings() = launchSettingsAction(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
  fun openDisplaySettings() = launchSettingsAction(Settings.ACTION_DISPLAY_SETTINGS)
  fun openBatterySettings() = launchSettingsAction(Intent.ACTION_POWER_USAGE_SUMMARY, Settings.ACTION_BATTERY_SAVER_SETTINGS)
  fun openSystemSettings() = launchSettingsAction(Settings.ACTION_SETTINGS)

  fun openWriteSettingsAccess() {
    runCatching {
      val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
        data = Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }
  }

  private fun launchSettingsAction(primaryAction: String, fallbackAction: String = Settings.ACTION_SETTINGS) {
    runCatching {
      context.startActivity(Intent(primaryAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure {
      runCatching {
        context.startActivity(Intent(fallbackAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
      }
    }
  }

  private fun findFlashCameraId(): String? {
    val cm = cameraManager ?: return null
    return runCatching {
      cm.cameraIdList.firstOrNull { id ->
        val chars = cm.getCameraCharacteristics(id)
        val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        val lensFacing = chars.get(CameraCharacteristics.LENS_FACING)
        hasFlash && (lensFacing == CameraCharacteristics.LENS_FACING_BACK || lensFacing == null)
      } ?: cm.cameraIdList.firstOrNull { id ->
        cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
      }
    }.getOrNull()
  }
}
