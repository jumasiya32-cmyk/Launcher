package com.example.ui

import android.app.Activity
import android.app.Application
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.NotificationBridge
import com.example.data.SystemControlManager
import com.example.model.AccentPalette
import com.example.model.AppCategory
import com.example.model.AppLanguage
import com.example.model.ControlPanelSide
import com.example.model.ControlPanelState
import com.example.model.DoubleTapAction
import com.example.model.FocusTimerState
import com.example.model.IconShapeStyle
import com.example.model.InstalledApp
import com.example.model.LauncherSettings
import com.example.model.NotificationItem
import com.example.model.QuickNote
import com.example.model.WallpaperOption
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

  private val appsRepo = InstalledAppsRepository(application)
  private val prefsRepo = LauncherPreferencesRepository(application)
  val systemControl = SystemControlManager(application)

  private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
  val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

  val settings: StateFlow<LauncherSettings> = prefsRepo.settingsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = LauncherSettings(),
  )

  val quickNotes: StateFlow<List<QuickNote>> = prefsRepo.quickNotesFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  val launchCounts: StateFlow<Map<String, Int>> = prefsRepo.launchCountsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyMap(),
  )

  val controlState: StateFlow<ControlPanelState> = systemControl.state
  val notifications: StateFlow<List<NotificationItem>> = NotificationBridge.notifications

  private val _notificationAccessGranted = MutableStateFlow(NotificationBridge.isAccessGranted(application))
  val notificationAccessGranted: StateFlow<Boolean> = _notificationAccessGranted.asStateFlow()

  private val _controlPanelSide = MutableStateFlow(ControlPanelSide.CONTROLS)
  val controlPanelSide: StateFlow<ControlPanelSide> = _controlPanelSide.asStateFlow()

  private val _focusTimer = MutableStateFlow(FocusTimerState())
  val focusTimer: StateFlow<FocusTimerState> = _focusTimer.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedCategory = MutableStateFlow(AppCategory.ALL)
  val selectedCategory: StateFlow<AppCategory> = _selectedCategory.asStateFlow()

  private val _showHiddenInDrawer = MutableStateFlow(false)
  val showHiddenInDrawer: StateFlow<Boolean> = _showHiddenInDrawer.asStateFlow()

  private val _isControlPanelOpen = MutableStateFlow(false)
  val isControlPanelOpen: StateFlow<Boolean> = _isControlPanelOpen.asStateFlow()

  private val _isAppDrawerOpen = MutableStateFlow(false)
  val isAppDrawerOpen: StateFlow<Boolean> = _isAppDrawerOpen.asStateFlow()

  private val _isSettingsOpen = MutableStateFlow(false)
  val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

  private val _selectedAppForMenu = MutableStateFlow<InstalledApp?>(null)
  val selectedAppForMenu: StateFlow<InstalledApp?> = _selectedAppForMenu.asStateFlow()

  private val _clockMillis = MutableStateFlow(System.currentTimeMillis())
  val clockMillis: StateFlow<Long> = _clockMillis.asStateFlow()

  val frequentApps: StateFlow<List<InstalledApp>> = combine(
    installedApps,
    launchCounts,
    settings,
  ) { apps, counts, cfg ->
    apps.filter { it.packageName !in cfg.hiddenPackages }
      .sortedWith(
        compareByDescending<InstalledApp> { counts[it.packageName] ?: 0 }
          .thenBy { it.label.lowercase() }
      )
      .take(8)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  private var focusJob: Job? = null

  init {
    systemControl.startObserving()
    refreshApps()
    viewModelScope.launch {
      appsRepo.packageChangesFlow().collect {
        refreshApps()
      }
    }
    viewModelScope.launch {
      while (true) {
        _clockMillis.value = System.currentTimeMillis()
        delay(10_000L)
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    systemControl.stopObserving()
  }

  fun refreshApps() {
    viewModelScope.launch {
      val apps = appsRepo.loadInstalledApps()
      _installedApps.value = apps
      val currentSettings = prefsRepo.settingsFlow.first()
      if (!currentSettings.hasInitializedDefaults && apps.isNotEmpty()) {
        val preferredDockKeywords = listOf("dialer", "phone", "messaging", "sms", "browser", "chrome", "camera")
        val dock = apps.filter { app ->
          val p = app.packageName.lowercase()
          preferredDockKeywords.any { p.contains(it) }
        }.distinctBy { it.packageName }.take(4).map { it.packageName }

        val pinned = apps.filterNot { it.packageName in dock }
          .take(8)
          .map { it.packageName }
        prefsRepo.initializeDefaultPinsIfNeeded(defaultPinned = pinned, defaultDock = dock)
      }
    }
  }

  fun refreshSystemState() {
    systemControl.refresh()
    val granted = NotificationBridge.isAccessGranted(getApplication())
    _notificationAccessGranted.value = granted
    if (granted) {
      NotificationBridge.refreshFromService()
    }
  }

  fun openControlPanel(side: ControlPanelSide = ControlPanelSide.CONTROLS) {
    refreshSystemState()
    _controlPanelSide.value = side
    _isControlPanelOpen.value = true
  }

  fun setControlPanelSide(side: ControlPanelSide) {
    _controlPanelSide.value = side
  }

  fun openNotificationAccessSettings() {
    NotificationBridge.openNotificationAccessSettings(getApplication())
  }

  fun openNotification(item: NotificationItem) {
    if (NotificationBridge.openNotification(item)) {
      closeControlPanel()
    }
  }

  fun dismissNotification(key: String) {
    NotificationBridge.dismissNotification(key)
  }

  fun clearAllNotifications() {
    NotificationBridge.clearAllNotifications()
  }

  fun closeControlPanel() {
    _isControlPanelOpen.value = false
  }

  fun openAppDrawer(focusSearch: Boolean = false) {
    if (!focusSearch) _searchQuery.value = ""
    _isAppDrawerOpen.value = true
  }

  fun closeAppDrawer() {
    _isAppDrawerOpen.value = false
    _searchQuery.value = ""
  }

  fun openSettings() {
    _isSettingsOpen.value = true
  }

  fun closeSettings() {
    _isSettingsOpen.value = false
  }

  fun openAppContextMenu(app: InstalledApp) {
    _selectedAppForMenu.value = app
  }

  fun closeAppContextMenu() {
    _selectedAppForMenu.value = null
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setSelectedCategory(category: AppCategory) {
    _selectedCategory.value = category
  }

  fun toggleShowHiddenInDrawer() {
    _showHiddenInDrawer.update { !it }
  }

  fun launchApp(app: InstalledApp) {
    appsRepo.launchApp(app)
    viewModelScope.launch {
      prefsRepo.incrementLaunchCount(app.packageName)
    }
  }

  fun launchDialer() = appsRepo.launchDialer()
  fun launchCamera() = appsRepo.launchCamera()
  fun launchBrowser(query: String? = null) = appsRepo.launchBrowserOrSearch(query)
  fun openAppInfo(packageName: String) = appsRepo.openAppInfo(packageName)
  fun uninstallApp(packageName: String) = appsRepo.uninstallApp(packageName)
  fun openDefaultLauncherSettings() = appsRepo.openHomeLauncherSettings()

  fun handleDoubleTap() {
    when (settings.value.doubleTapAction) {
      DoubleTapAction.CONTROL_PANEL -> openControlPanel()
      DoubleTapAction.SEARCH -> openAppDrawer(focusSearch = true)
      DoubleTapAction.FLASHLIGHT -> systemControl.toggleFlashlight()
      DoubleTapAction.NONE -> Unit
    }
  }

  fun togglePin(packageName: String) {
    viewModelScope.launch { prefsRepo.togglePinPackage(packageName) }
  }

  fun toggleDock(packageName: String) {
    viewModelScope.launch { prefsRepo.toggleDockPackage(packageName) }
  }

  fun setHidden(packageName: String, hidden: Boolean) {
    viewModelScope.launch { prefsRepo.setHidden(packageName, hidden) }
  }

  fun setWallpaper(option: WallpaperOption, customUri: String? = null) {
    viewModelScope.launch { prefsRepo.updateWallpaper(option, customUri) }
  }

  fun setWallpaperEffects(dim: Float, blur: Float) {
    viewModelScope.launch { prefsRepo.updateWallpaperEffects(dim, blur) }
  }

  fun setIconShape(shape: IconShapeStyle) {
    viewModelScope.launch { prefsRepo.updateIconShape(shape) }
  }

  fun setGridColumns(columns: Int) {
    viewModelScope.launch { prefsRepo.updateGridColumns(columns) }
  }

  fun setShowLabels(show: Boolean) {
    viewModelScope.launch { prefsRepo.updateShowLabels(show) }
  }

  fun setAccentPalette(palette: AccentPalette) {
    viewModelScope.launch { prefsRepo.updateAccentPalette(palette) }
  }

  fun setDoubleTapAction(action: DoubleTapAction) {
    viewModelScope.launch { prefsRepo.updateDoubleTapAction(action) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { prefsRepo.updateLanguage(language) }
  }

  fun addQuickNote(text: String) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch {
      val updated = listOf(
        QuickNote(
          id = UUID.randomUUID().toString(),
          text = clean,
          isDone = false,
          createdAt = System.currentTimeMillis(),
        )
      ) + quickNotes.value
      prefsRepo.saveNotes(updated)
    }
  }

  fun toggleQuickNote(id: String) {
    viewModelScope.launch {
      val updated = quickNotes.value.map { note ->
        if (note.id == id) note.copy(isDone = !note.isDone) else note
      }
      prefsRepo.saveNotes(updated)
    }
  }

  fun deleteQuickNote(id: String) {
    viewModelScope.launch {
      val updated = quickNotes.value.filterNot { it.id == id }
      prefsRepo.saveNotes(updated)
    }
  }

  fun setFocusPreset(minutes: Int) {
    focusJob?.cancel()
    val secs = minutes * 60
    _focusTimer.value = FocusTimerState(
      totalSeconds = secs,
      remainingSeconds = secs,
      isRunning = false,
      presetMinutes = minutes,
    )
  }

  fun toggleFocusTimer() {
    val current = _focusTimer.value
    if (current.isRunning) {
      focusJob?.cancel()
      _focusTimer.update { it.copy(isRunning = false) }
    } else {
      val startSeconds = if (current.remainingSeconds <= 0) current.totalSeconds else current.remainingSeconds
      _focusTimer.update { it.copy(remainingSeconds = startSeconds, isRunning = true) }
      focusJob?.cancel()
      focusJob = viewModelScope.launch {
        while (_focusTimer.value.isRunning && _focusTimer.value.remainingSeconds > 0) {
          delay(1_000L)
          _focusTimer.update { state ->
            val next = (state.remainingSeconds - 1).coerceAtLeast(0)
            if (next == 0) {
              vibrateShort()
              state.copy(remainingSeconds = 0, isRunning = false)
            } else {
              state.copy(remainingSeconds = next)
            }
          }
        }
      }
    }
  }

  fun resetFocusTimer() {
    focusJob?.cancel()
    val current = _focusTimer.value
    _focusTimer.value = current.copy(
      remainingSeconds = current.totalSeconds,
      isRunning = false,
    )
  }

  fun setBrightness(fraction: Float, activity: Activity?) {
    systemControl.setBrightness(fraction, activity)
  }

  private fun vibrateShort() {
    runCatching {
      val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(VibrationEffect.createOneShot(220L, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        vibrator?.vibrate(220L)
      }
    }
  }
}
