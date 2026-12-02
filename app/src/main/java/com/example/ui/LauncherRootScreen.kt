package com.example.ui

import android.net.Uri
import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.StringsProvider
import com.example.model.ControlPanelSide
import com.example.model.InstalledApp
import com.example.model.WallpaperOption
import com.example.ui.components.AppContextMenuDialog
import com.example.ui.components.AppDrawerSheet
import com.example.ui.components.AppIconTile
import com.example.ui.components.ControlPanelOverlay
import com.example.ui.components.CustomizationStudioSheet
import com.example.ui.components.HomeMainPage
import com.example.ui.components.SmartFoldersPage
import com.example.ui.components.TodayHubPage
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianGlassElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherRootScreen(viewModel: LauncherViewModel) {
  val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val controlState by viewModel.controlState.collectAsStateWithLifecycle()
  val notifications by viewModel.notifications.collectAsStateWithLifecycle()
  val notificationAccessGranted by viewModel.notificationAccessGranted.collectAsStateWithLifecycle()
  val controlPanelSide by viewModel.controlPanelSide.collectAsStateWithLifecycle()
  val quickNotes by viewModel.quickNotes.collectAsStateWithLifecycle()
  val frequentApps by viewModel.frequentApps.collectAsStateWithLifecycle()
  val focusTimer by viewModel.focusTimer.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val showHidden by viewModel.showHiddenInDrawer.collectAsStateWithLifecycle()
  val isControlOpen by viewModel.isControlPanelOpen.collectAsStateWithLifecycle()
  val isDrawerOpen by viewModel.isAppDrawerOpen.collectAsStateWithLifecycle()
  val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
  val selectedAppForMenu by viewModel.selectedAppForMenu.collectAsStateWithLifecycle()
  val clockMillis by viewModel.clockMillis.collectAsStateWithLifecycle()

  val strings = remember(settings.language) { StringsProvider.get(settings.language) }
  val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
  val scope = rememberCoroutineScope()
  var rootWidthPx by remember { mutableIntStateOf(0) }

  val appByPackage = remember(installedApps) {
    installedApps.associateBy { it.packageName }
  }
  val pinnedApps = remember(settings.pinnedPackages, appByPackage, settings.hiddenPackages) {
    settings.pinnedPackages
      .filterNot { it in settings.hiddenPackages }
      .mapNotNull { appByPackage[it] }
  }
  val dockApps = remember(settings.dockPackages, appByPackage, settings.hiddenPackages) {
    settings.dockPackages
      .filterNot { it in settings.hiddenPackages }
      .mapNotNull { appByPackage[it] }
      .take(4)
  }

  Box(modifier = Modifier.fillMaxSize()) {
    // 1. Wallpaper Background Layer (Full Bleed)
    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.wallpaperBlur > 0.5f) {
      Modifier.blur(settings.wallpaperBlur.dp)
    } else {
      Modifier
    }

    if (settings.wallpaperOption == WallpaperOption.CUSTOM && !settings.customWallpaperUri.isNullOrBlank()) {
      AsyncImage(
        model = Uri.parse(settings.customWallpaperUri),
        contentDescription = stringResource(R.string.cd_wallpaper),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().then(blurModifier),
      )
    } else {
      val wpRes = when (settings.wallpaperOption) {
        WallpaperOption.DUSK -> R.drawable.img_wallpaper_dusk
        WallpaperOption.PRISM -> R.drawable.img_wallpaper_prism
        else -> R.drawable.img_wallpaper_aurora
      }
      Image(
        painter = painterResource(id = wpRes),
        contentDescription = stringResource(R.string.cd_wallpaper),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().then(blurModifier),
      )
    }

    // Dim overlay
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(ObsidianBlack.copy(alpha = settings.wallpaperDim)),
    )

    // 2. Main Home Pager + Persistent Floating Dock
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .onSizeChanged { rootWidthPx = it.width }
        .pointerInput(rootWidthPx) {
          var dragSum = 0f
          var dragStartX = 0f
          detectVerticalDragGestures(
            onDragStart = { startOffset ->
              dragSum = 0f
              dragStartX = startOffset.x
            },
            onVerticalDrag = { _, dragAmount -> dragSum += dragAmount },
            onDragEnd = {
              if (dragSum > 110f) {
                val side = if (rootWidthPx > 0 && dragStartX < rootWidthPx / 2f) {
                  ControlPanelSide.NOTIFICATIONS
                } else {
                  ControlPanelSide.CONTROLS
                }
                viewModel.openControlPanel(side)
              } else if (dragSum < -110f) {
                viewModel.openAppDrawer()
              }
            },
          )
        },
    ) {
      // Top Page Indicator Strip
      Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp, bottom = 4.dp),
      ) {
        listOf(strings.tabHub, strings.tabHome, strings.tabCategories).forEachIndexed { idx, label ->
          val active = pagerState.currentPage == idx
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(CircleShape)
              .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
              .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Box(
              modifier = Modifier
                .size(width = if (active) 18.dp else 6.dp, height = 6.dp)
                .clip(CircleShape)
                .background(
                  if (active) MaterialTheme.colorScheme.primary
                  else TextSecondary.copy(alpha = 0.45f)
                ),
            )
            if (active) {
              Spacer(Modifier.width(6.dp))
              Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
              )
            }
          }
        }
      }

      // 3-Page Launcher Pager
      HorizontalPager(
        state = pagerState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .widthIn(max = 640.dp)
          .align(Alignment.CenterHorizontally),
      ) { page ->
        when (page) {
          0 -> TodayHubPage(
            controlState = controlState,
            focusTimer = focusTimer,
            quickNotes = quickNotes,
            frequentApps = frequentApps,
            settings = settings,
            strings = strings,
            onOpenControlPanel = { viewModel.openControlPanel(ControlPanelSide.CONTROLS) },
            onToggleFocusTimer = { viewModel.toggleFocusTimer() },
            onResetFocusTimer = { viewModel.resetFocusTimer() },
            onSelectFocusPreset = { viewModel.setFocusPreset(it) },
            onAddNote = { viewModel.addQuickNote(it) },
            onToggleNote = { viewModel.toggleQuickNote(it) },
            onDeleteNote = { viewModel.deleteQuickNote(it) },
            onAppClick = { viewModel.launchApp(it) },
            onAppLongClick = { viewModel.openAppContextMenu(it) },
          )

          1 -> HomeMainPage(
            clockMillis = clockMillis,
            controlState = controlState,
            notificationCount = notifications.size,
            pinnedApps = pinnedApps,
            settings = settings,
            strings = strings,
            onOpenNotifications = { viewModel.openControlPanel(ControlPanelSide.NOTIFICATIONS) },
            onOpenControlPanel = { viewModel.openControlPanel(ControlPanelSide.CONTROLS) },
            onOpenSearch = { viewModel.openAppDrawer(focusSearch = true) },
            onOpenSettings = { viewModel.openSettings() },
            onOpenDrawer = { viewModel.openAppDrawer() },
            onDoubleTapHome = { viewModel.handleDoubleTap() },
            onAppClick = { viewModel.launchApp(it) },
            onAppLongClick = { viewModel.openAppContextMenu(it) },
          )

          2 -> SmartFoldersPage(
            apps = installedApps,
            settings = settings,
            strings = strings,
            onSelectCategoryInDrawer = { cat ->
              viewModel.setSelectedCategory(cat)
              viewModel.openAppDrawer()
            },
            onAppClick = { viewModel.launchApp(it) },
            onAppLongClick = { viewModel.openAppContextMenu(it) },
          )
        }
      }

      // Floating Glass Dock
      FloatingLauncherDock(
        dockApps = dockApps,
        iconShape = settings.iconShape,
        phoneLabel = strings.phoneLabel,
        browserLabel = strings.browserLabel,
        cameraLabel = strings.cameraLabel,
        appsLabel = strings.appsLabel,
        controlLabel = strings.controlLabel,
        onLaunchDialer = { viewModel.launchDialer() },
        onLaunchBrowser = { viewModel.launchBrowser() },
        onLaunchCamera = { viewModel.launchCamera() },
        onOpenDrawer = { viewModel.openAppDrawer() },
        onOpenControlPanel = { viewModel.openControlPanel(ControlPanelSide.CONTROLS) },
        onAppClick = { viewModel.launchApp(it) },
        onAppLongClick = { viewModel.openAppContextMenu(it) },
        modifier = Modifier
          .widthIn(max = 560.dp)
          .align(Alignment.CenterHorizontally)
          .padding(horizontal = 16.dp, vertical = 10.dp),
      )
    }

    // 3. App Drawer Overlay
    AppDrawerSheet(
      visible = isDrawerOpen,
      apps = installedApps,
      settings = settings,
      searchQuery = searchQuery,
      selectedCategory = selectedCategory,
      showHidden = showHidden,
      strings = strings,
      onSearchChange = { viewModel.setSearchQuery(it) },
      onCategoryChange = { viewModel.setSelectedCategory(it) },
      onToggleShowHidden = { viewModel.toggleShowHiddenInDrawer() },
      onAppClick = { viewModel.launchApp(it) },
      onAppLongClick = { viewModel.openAppContextMenu(it) },
      onSearchWeb = { query -> viewModel.launchBrowser(query) },
      onDismiss = { viewModel.closeAppDrawer() },
    )

    // 4. Control Panel Overlay (Left = Notifications, Right = Controls)
    ControlPanelOverlay(
      visible = isControlOpen,
      activeSide = controlPanelSide,
      state = controlState,
      notifications = notifications,
      notificationAccessGranted = notificationAccessGranted,
      focusTimer = focusTimer,
      strings = strings,
      systemControl = viewModel.systemControl,
      onSideChange = { viewModel.setControlPanelSide(it) },
      onOpenNotificationAccess = { viewModel.openNotificationAccessSettings() },
      onOpenNotification = { viewModel.openNotification(it) },
      onDismissNotification = { viewModel.dismissNotification(it) },
      onClearAllNotifications = { viewModel.clearAllNotifications() },
      onBrightnessChange = { value, activity -> viewModel.setBrightness(value, activity) },
      onToggleFocusTimer = { viewModel.toggleFocusTimer() },
      onResetFocusTimer = { viewModel.resetFocusTimer() },
      onOpenLauncherSettings = { viewModel.openSettings() },
      onDismiss = { viewModel.closeControlPanel() },
    )

    // 5. Customization Studio Overlay
    CustomizationStudioSheet(
      visible = isSettingsOpen,
      settings = settings,
      installedApps = installedApps,
      strings = strings,
      onSelectWallpaper = { option, uri -> viewModel.setWallpaper(option, uri) },
      onWallpaperEffectsChange = { dim, blur -> viewModel.setWallpaperEffects(dim, blur) },
      onSelectAccent = { viewModel.setAccentPalette(it) },
      onSelectIconShape = { viewModel.setIconShape(it) },
      onSelectGridColumns = { viewModel.setGridColumns(it) },
      onToggleShowLabels = { viewModel.setShowLabels(it) },
      onSelectDoubleTap = { viewModel.setDoubleTapAction(it) },
      onSelectLanguage = { viewModel.setLanguage(it) },
      onUnhideApp = { viewModel.setHidden(it, false) },
      onOpenDefaultLauncherSettings = { viewModel.openDefaultLauncherSettings() },
      onDismiss = { viewModel.closeSettings() },
    )

    // 6. Long-Press App Context Menu Dialog
    AppContextMenuDialog(
      app = selectedAppForMenu,
      settings = settings,
      strings = strings,
      onLaunch = { viewModel.launchApp(it) },
      onTogglePin = { viewModel.togglePin(it) },
      onToggleDock = { viewModel.toggleDock(it) },
      onToggleHide = { pkg, hide -> viewModel.setHidden(pkg, hide) },
      onAppInfo = { viewModel.openAppInfo(it) },
      onUninstall = { viewModel.uninstallApp(it) },
      onDismiss = { viewModel.closeAppContextMenu() },
    )
  }
}

@Composable
private fun FloatingLauncherDock(
  dockApps: List<InstalledApp>,
  iconShape: com.example.model.IconShapeStyle,
  phoneLabel: String,
  browserLabel: String,
  cameraLabel: String,
  appsLabel: String,
  controlLabel: String,
  onLaunchDialer: () -> Unit,
  onLaunchBrowser: () -> Unit,
  onLaunchCamera: () -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenControlPanel: () -> Unit,
  onAppClick: (InstalledApp) -> Unit,
  onAppLongClick: (InstalledApp) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(28.dp),
    color = ObsidianGlassElevated,
    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.7f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
      if (dockApps.size >= 2) {
        val leftApps = dockApps.take(2)
        val rightApps = dockApps.drop(2).take(1)
        leftApps.forEach { app ->
          AppIconTile(
            app = app,
            shapeStyle = iconShape,
            showLabel = false,
            iconSize = 48.dp,
            onClick = { onAppClick(app) },
            onLongClick = { onAppLongClick(app) },
          )
        }
        DockSystemButton(
          icon = Icons.Rounded.Apps,
          contentDescription = appsLabel,
          isHighlighted = true,
          onClick = onOpenDrawer,
          modifier = Modifier.testTag("app_drawer_button"),
        )
        if (rightApps.isNotEmpty()) {
          rightApps.forEach { app ->
            AppIconTile(
              app = app,
              shapeStyle = iconShape,
              showLabel = false,
              iconSize = 48.dp,
              onClick = { onAppClick(app) },
              onLongClick = { onAppLongClick(app) },
            )
          }
        } else {
          DockSystemButton(
            icon = Icons.Rounded.CameraAlt,
            contentDescription = cameraLabel,
            onClick = onLaunchCamera,
            modifier = Modifier.testTag("dock_camera_button"),
          )
        }
        DockSystemButton(
          icon = Icons.Rounded.Tune,
          contentDescription = controlLabel,
          onClick = onOpenControlPanel,
          modifier = Modifier.testTag("dock_control_button"),
        )
      } else {
        DockSystemButton(
          icon = Icons.Rounded.Call,
          contentDescription = phoneLabel,
          onClick = onLaunchDialer,
          modifier = Modifier.testTag("dock_phone_button"),
        )
        DockSystemButton(
          icon = Icons.Rounded.Public,
          contentDescription = browserLabel,
          onClick = onLaunchBrowser,
          modifier = Modifier.testTag("dock_browser_button"),
        )
        DockSystemButton(
          icon = Icons.Rounded.Apps,
          contentDescription = appsLabel,
          isHighlighted = true,
          onClick = onOpenDrawer,
          modifier = Modifier.testTag("app_drawer_button"),
        )
        DockSystemButton(
          icon = Icons.Rounded.CameraAlt,
          contentDescription = cameraLabel,
          onClick = onLaunchCamera,
          modifier = Modifier.testTag("dock_camera_button"),
        )
        DockSystemButton(
          icon = Icons.Rounded.Tune,
          contentDescription = controlLabel,
          onClick = onOpenControlPanel,
          modifier = Modifier.testTag("dock_control_button"),
        )
      }
    }
  }
}

@Composable
private fun DockSystemButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isHighlighted: Boolean = false,
) {
  IconButton(
    onClick = onClick,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .size(50.dp)
      .clip(RoundedCornerShape(18.dp))
      .background(
        if (isHighlighted) MaterialTheme.colorScheme.primary
        else Color.White.copy(alpha = 0.08f)
      )
      .border(
        width = 0.75.dp,
        color = if (isHighlighted) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(18.dp),
      ),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = if (isHighlighted) MaterialTheme.colorScheme.onPrimary else TextPrimary,
      modifier = Modifier.size(24.dp),
    )
  }
}
