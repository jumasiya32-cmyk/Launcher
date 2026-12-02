package com.example.data

import com.example.model.AppCategory
import com.example.model.AppLanguage
import com.example.model.DoubleTapAction
import com.example.model.IconShapeStyle
import com.example.model.WallpaperOption

data class UiStrings(
  val appName: String,
  val tabHub: String,
  val tabHome: String,
  val tabCategories: String,
  val searchHint: String,
  val controlPanelTitle: String,
  val controlPanelSubtitle: String,
  val allAppsTitle: String,
  val settingsTitle: String,
  val wifi: String,
  val internet: String,
  val bluetooth: String,
  val flashlight: String,
  val airplaneMode: String,
  val location: String,
  val autoRotate: String,
  val soundModeNormal: String,
  val soundModeVibrate: String,
  val soundModeSilent: String,
  val brightness: String,
  val systemPermissionShort: String,
  val volumeMedia: String,
  val volumeRing: String,
  val volumeAlarm: String,
  val battery: String,
  val charging: String,
  val ram: String,
  val storage: String,
  val focusTimer: String,
  val focusStart: String,
  val focusPause: String,
  val focusReset: String,
  val quickNotes: String,
  val addNoteHint: String,
  val addNoteAction: String,
  val noNotesYet: String,
  val frequentApps: String,
  val pinnedAppsTitle: String,
  val pinnedAppsEmptyTip: String,
  val openDrawerButton: String,
  val openSettings: String,
  val openDisplaySettings: String,
  val openBatterySettings: String,
  val openSoundPanel: String,
  val setDefaultLauncher: String,
  val setDefaultLauncherDesc: String,
  val wallpaperSection: String,
  val pickCustomPhoto: String,
  val wallpaperDim: String,
  val wallpaperBlur: String,
  val accentSection: String,
  val iconShapeSection: String,
  val gridColumnsLabel: String,
  val showLabelsLabel: String,
  val doubleTapSection: String,
  val languageSection: String,
  val hiddenAppsSection: String,
  val noHiddenApps: String,
  val unhide: String,
  val launchApp: String,
  val pinToHome: String,
  val unpinFromHome: String,
  val addToDock: String,
  val removeFromDock: String,
  val hideApp: String,
  val appInfo: String,
  val uninstallApp: String,
  val searchWebFallback: String,
  val mathResultPrefix: String,
  val appsCountSuffix: String,
  val noAppsFound: String,
  val showHiddenToggle: String,
  val on: String,
  val off: String,
  val grantBtPermission: String,
  val doubleTapHint: String,
  val swipeUpHint: String,
  val swipeDownHint: String,
  val phoneLabel: String,
  val browserLabel: String,
  val cameraLabel: String,
  val appsLabel: String,
  val controlLabel: String,
  val notificationsTab: String,
  val controlsTab: String,
  val notificationsTitle: String,
  val notificationsEmptyTitle: String,
  val notificationsEmptyDesc: String,
  val notificationAccessTitle: String,
  val notificationAccessDesc: String,
  val notificationAccessGrant: String,
  val clearAllNotifications: String,
  val ongoingBadge: String,
  val categoryLabel: (AppCategory) -> String,
  val shapeLabel: (IconShapeStyle) -> String,
  val wallpaperLabel: (WallpaperOption) -> String,
  val doubleTapLabel: (DoubleTapAction) -> String,
)

object StringsProvider {
  private val swahili = UiStrings(
    appName = "Nuru Launcher",
    tabHub = "Dashibodi",
    tabHome = "Nyumbani",
    tabCategories = "Makundi",
    searchHint = "Tafuta programu au piga hesabu (mf. 25*4)...",
    controlPanelTitle = "Control Panel",
    controlPanelSubtitle = "Udhibiti wa haraka wa simu",
    allAppsTitle = "Programu Zote",
    settingsTitle = "Studio ya Launcher",
    wifi = "Wi-Fi",
    internet = "Data / Mtandao",
    bluetooth = "Bluetooth",
    flashlight = "Tochi",
    airplaneMode = "Hali ya Ndege",
    location = "Mahali (GPS)",
    autoRotate = "Zungusha Skrini",
    soundModeNormal = "Sauti",
    soundModeVibrate = "Mtetemo",
    soundModeSilent = "Kimya",
    brightness = "Mwangaza",
    systemPermissionShort = "Ruhusa ya Mfumo",
    volumeMedia = "Media",
    volumeRing = "Mlio",
    volumeAlarm = "Kengele",
    battery = "Betri",
    charging = "Inachaji",
    ram = "RAM",
    storage = "Hifadhi",
    focusTimer = "Muda wa Kazi (Focus)",
    focusStart = "Anza",
    focusPause = "Simamisha",
    focusReset = "Weka Upya",
    quickNotes = "Maelezo ya Haraka",
    addNoteHint = "Andika jukumu au kumbusho...",
    addNoteAction = "Ongeza",
    noNotesYet = "Hakuna maelezo bado. Andika jambo la kukumbuka hapa.",
    frequentApps = "Unazotumia Zaidi",
    pinnedAppsTitle = "Programu za Haraka",
    pinnedAppsEmptyTip = "Shikilia programu yoyote kwenye App Drawer ili kuibandika hapa.",
    openDrawerButton = "Fungua Programu Zote",
    openSettings = "Mipangilio",
    openDisplaySettings = "Skrini",
    openBatterySettings = "Betri",
    openSoundPanel = "Sauti Kamili",
    setDefaultLauncher = "Weka kama Launcher Kuu",
    setDefaultLauncherDesc = "Chagua Nuru Launcher kuwa skrini ya nyumbani ya kudumu",
    wallpaperSection = "Picha ya Mandhari (Wallpaper)",
    pickCustomPhoto = "Chagua Picha Yako",
    wallpaperDim = "Giza la Mandhari",
    wallpaperBlur = "Ukungu (Blur)",
    accentSection = "Rangi ya Mfumo",
    iconShapeSection = "Umbo la Aikoni",
    gridColumnsLabel = "Safu za Gridi",
    showLabelsLabel = "Onyesha Majina ya Programu",
    doubleTapSection = "Bonyeza Mara Mbili Skrini",
    languageSection = "Lugha / Language",
    hiddenAppsSection = "Programu Zilizofichwa",
    noHiddenApps = "Hakuna programu iliyofichwa.",
    unhide = "Onyesha",
    launchApp = "Fungua Programu",
    pinToHome = "Bandika Nyumbani",
    unpinFromHome = "Ondoa Nyumbani",
    addToDock = "Weka Kwenye Dock",
    removeFromDock = "Ondoa Kwenye Dock",
    hideApp = "Ficha Programu",
    appInfo = "Taarifa za Programu",
    uninstallApp = "Futa (Uninstall)",
    searchWebFallback = "Tafuta mtandaoni:",
    mathResultPrefix = "Jibu",
    appsCountSuffix = "programu",
    noAppsFound = "Hakuna programu iliyopatikana",
    showHiddenToggle = "Zilizofichwa",
    on = "Washa",
    off = "Zima",
    grantBtPermission = "Ruhusa",
    doubleTapHint = "Gusa mara 2",
    swipeUpHint = "Telezesha juu kwa programu",
    swipeDownHint = "Telezesha chini kwa Control Panel",
    phoneLabel = "Simu",
    browserLabel = "Kivinjari",
    cameraLabel = "Kamera",
    appsLabel = "Programu",
    controlLabel = "Control",
    notificationsTab = "Arifa",
    controlsTab = "Udhibiti",
    notificationsTitle = "Arifa za Simu",
    notificationsEmptyTitle = "Hakuna Arifa Mpya",
    notificationsEmptyDesc = "Arifa zako zote za WhatsApp, SMS, simu na programu nyingine zitaonekana hapa.",
    notificationAccessTitle = "Ruhusu Kusoma Arifa",
    notificationAccessDesc = "Washa ruhusa ya Notification Access ili Nuru Launcher ikuonyeshe na kudhibiti arifa zako upande huu wa kushoto.",
    notificationAccessGrant = "Washa Ruhusa ya Arifa",
    clearAllNotifications = "Futa Zote",
    ongoingBadge = "Inaendelea",
    categoryLabel = { cat ->
      when (cat) {
        AppCategory.ALL -> "Zote"
        AppCategory.COMMUNICATION -> "Mawasiliano"
        AppCategory.MEDIA -> "Burudani"
        AppCategory.PRODUCTIVITY -> "Kazi"
        AppCategory.TOOLS -> "Zana"
        AppCategory.GAMES -> "Michezo"
        AppCategory.OTHER -> "Nyingine"
      }
    },
    shapeLabel = { shape ->
      when (shape) {
        IconShapeStyle.SQUIRCLE -> "Squircle"
        IconShapeStyle.CIRCLE -> "Duara"
        IconShapeStyle.ROUNDED -> "Mraba Laini"
        IconShapeStyle.TEARDROP -> "Tone"
      }
    },
    wallpaperLabel = { wp ->
      when (wp) {
        WallpaperOption.AURORA -> "Aurora"
        WallpaperOption.DUSK -> "Machweo"
        WallpaperOption.PRISM -> "Kioo"
        WallpaperOption.CUSTOM -> "Picha Yako"
      }
    },
    doubleTapLabel = { act ->
      when (act) {
        DoubleTapAction.CONTROL_PANEL -> "Control Panel"
        DoubleTapAction.SEARCH -> "Tafuta Programu"
        DoubleTapAction.FLASHLIGHT -> "Washa/Zima Tochi"
        DoubleTapAction.NONE -> "Hakuna"
      }
    },
  )

  private val english = UiStrings(
    appName = "Nuru Launcher",
    tabHub = "Today Hub",
    tabHome = "Home",
    tabCategories = "Folders",
    searchHint = "Search apps or calculate (e.g. 25*4)...",
    controlPanelTitle = "Control Panel",
    controlPanelSubtitle = "Quick system & device controls",
    allAppsTitle = "All Apps",
    settingsTitle = "Launcher Studio",
    wifi = "Wi-Fi",
    internet = "Mobile Data",
    bluetooth = "Bluetooth",
    flashlight = "Flashlight",
    airplaneMode = "Airplane Mode",
    location = "Location",
    autoRotate = "Auto-Rotate",
    soundModeNormal = "Ring",
    soundModeVibrate = "Vibrate",
    soundModeSilent = "Silent",
    brightness = "Brightness",
    systemPermissionShort = "System Access",
    volumeMedia = "Media",
    volumeRing = "Ring",
    volumeAlarm = "Alarm",
    battery = "Battery",
    charging = "Charging",
    ram = "RAM",
    storage = "Storage",
    focusTimer = "Focus Timer",
    focusStart = "Start",
    focusPause = "Pause",
    focusReset = "Reset",
    quickNotes = "Quick Notes",
    addNoteHint = "Add a quick task or reminder...",
    addNoteAction = "Add",
    noNotesYet = "No notes yet. Jot down anything you want to keep handy.",
    frequentApps = "Most Used",
    pinnedAppsTitle = "Pinned Apps",
    pinnedAppsEmptyTip = "Long-press any app in the App Drawer to pin it to Home.",
    openDrawerButton = "Open App Drawer",
    openSettings = "Settings",
    openDisplaySettings = "Display",
    openBatterySettings = "Battery",
    openSoundPanel = "Sound Panel",
    setDefaultLauncher = "Set as Default Launcher",
    setDefaultLauncherDesc = "Make Nuru Launcher your permanent phone home screen",
    wallpaperSection = "Wallpaper",
    pickCustomPhoto = "Pick Photo",
    wallpaperDim = "Wallpaper Dim",
    wallpaperBlur = "Blur Intensity",
    accentSection = "Accent Theme",
    iconShapeSection = "Icon Shape",
    gridColumnsLabel = "Grid Columns",
    showLabelsLabel = "Show App Labels",
    doubleTapSection = "Double-Tap Home Gesture",
    languageSection = "Language / Lugha",
    hiddenAppsSection = "Hidden Apps",
    noHiddenApps = "No hidden apps.",
    unhide = "Unhide",
    launchApp = "Open App",
    pinToHome = "Pin to Home",
    unpinFromHome = "Unpin from Home",
    addToDock = "Pin to Dock",
    removeFromDock = "Remove from Dock",
    hideApp = "Hide App",
    appInfo = "App Info",
    uninstallApp = "Uninstall",
    searchWebFallback = "Search web:",
    mathResultPrefix = "Result",
    appsCountSuffix = "apps",
    noAppsFound = "No matching apps found",
    showHiddenToggle = "Hidden",
    on = "On",
    off = "Off",
    grantBtPermission = "Allow",
    doubleTapHint = "Double-tap",
    swipeUpHint = "Swipe up for apps",
    swipeDownHint = "Swipe down for Control Panel",
    phoneLabel = "Phone",
    browserLabel = "Browser",
    cameraLabel = "Camera",
    appsLabel = "Apps",
    controlLabel = "Control",
    notificationsTab = "Notifications",
    controlsTab = "Controls",
    notificationsTitle = "Notifications",
    notificationsEmptyTitle = "All Caught Up",
    notificationsEmptyDesc = "Messages, missed calls, and app alerts will appear right here.",
    notificationAccessTitle = "Enable Notification Access",
    notificationAccessDesc = "Grant Notification Access so Nuru Launcher can display and manage your live notifications on the left side.",
    notificationAccessGrant = "Grant Access",
    clearAllNotifications = "Clear All",
    ongoingBadge = "Ongoing",
    categoryLabel = { cat ->
      when (cat) {
        AppCategory.ALL -> "All"
        AppCategory.COMMUNICATION -> "Social"
        AppCategory.MEDIA -> "Media"
        AppCategory.PRODUCTIVITY -> "Work"
        AppCategory.TOOLS -> "Tools"
        AppCategory.GAMES -> "Games"
        AppCategory.OTHER -> "Other"
      }
    },
    shapeLabel = { shape ->
      when (shape) {
        IconShapeStyle.SQUIRCLE -> "Squircle"
        IconShapeStyle.CIRCLE -> "Circle"
        IconShapeStyle.ROUNDED -> "Rounded"
        IconShapeStyle.TEARDROP -> "Teardrop"
      }
    },
    wallpaperLabel = { wp ->
      when (wp) {
        WallpaperOption.AURORA -> "Aurora"
        WallpaperOption.DUSK -> "Dusk"
        WallpaperOption.PRISM -> "Prism"
        WallpaperOption.CUSTOM -> "Custom"
      }
    },
    doubleTapLabel = { act ->
      when (act) {
        DoubleTapAction.CONTROL_PANEL -> "Control Panel"
        DoubleTapAction.SEARCH -> "App Search"
        DoubleTapAction.FLASHLIGHT -> "Toggle Flashlight"
        DoubleTapAction.NONE -> "None"
      }
    },
  )

  fun get(language: AppLanguage): UiStrings = when (language) {
    AppLanguage.SW -> swahili
    AppLanguage.EN -> english
  }
}
