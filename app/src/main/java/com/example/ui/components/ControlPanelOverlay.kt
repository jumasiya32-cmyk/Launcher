package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.media.AudioManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.data.SystemControlManager
import com.example.data.UiStrings
import com.example.model.ControlPanelSide
import com.example.model.ControlPanelState
import com.example.model.FocusTimerState
import com.example.model.NotificationItem
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianGlassElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.StatusGood
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ControlPanelOverlay(
  visible: Boolean,
  activeSide: ControlPanelSide,
  state: ControlPanelState,
  notifications: List<NotificationItem>,
  notificationAccessGranted: Boolean,
  focusTimer: FocusTimerState,
  strings: UiStrings,
  systemControl: SystemControlManager,
  onSideChange: (ControlPanelSide) -> Unit,
  onOpenNotificationAccess: () -> Unit,
  onOpenNotification: (NotificationItem) -> Unit,
  onDismissNotification: (String) -> Unit,
  onClearAllNotifications: () -> Unit,
  onBrightnessChange: (Float, Activity?) -> Unit,
  onToggleFocusTimer: () -> Unit,
  onResetFocusTimer: () -> Unit,
  onOpenLauncherSettings: () -> Unit,
  onDismiss: () -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }),
    exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 2 }),
  ) {
    BackHandler(enabled = visible) { onDismiss() }

    val context = LocalContext.current
    val activity = context as? Activity
    val btPermissionLauncher = rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission(),
      onResult = { systemControl.refresh() },
    )

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              ObsidianBlack.copy(alpha = 0.96f),
              ObsidianBlack.copy(alpha = 0.92f),
            )
          )
        )
        .pointerInput(Unit) {
          detectVerticalDragGestures { _, dragAmount ->
            if (dragAmount < -46f) onDismiss()
          }
        },
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(top = 10.dp),
      ) {
        // Shared Top Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.controlPanelTitle,
              style = MaterialTheme.typography.headlineMedium,
              color = TextPrimary,
            )
            Text(
              text = strings.controlPanelSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
              onClick = {
                onDismiss()
                onOpenLauncherSettings()
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(ObsidianSurfaceVariant)
                .testTag("control_studio_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = strings.settingsTitle,
                tint = TextPrimary,
              )
            }
            IconButton(
              onClick = { systemControl.openSystemSettings() },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(ObsidianSurfaceVariant)
                .testTag("control_system_settings_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = strings.openSettings,
                tint = TextPrimary,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .testTag("control_close_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }

        Spacer(Modifier.height(12.dp))

        BoxWithConstraints(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        ) {
          val isWide = maxWidth >= 680.dp

          if (isWide) {
            // Wide / Tablet Split View: Left = Notifications Only, Right = All Other Controls
            Row(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              NotificationsPane(
                notifications = notifications,
                accessGranted = notificationAccessGranted,
                strings = strings,
                onOpenAccessSettings = onOpenNotificationAccess,
                onOpenNotification = onOpenNotification,
                onDismissNotification = onDismissNotification,
                onClearAll = onClearAllNotifications,
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight(),
              )

              VerticalDivider(
                color = ObsidianOutline.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxHeight().padding(vertical = 8.dp),
              )

              ControlsPane(
                state = state,
                focusTimer = focusTimer,
                strings = strings,
                systemControl = systemControl,
                onRequestBluetoothPermission = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                  }
                },
                onBrightnessChange = { onBrightnessChange(it, activity) },
                onToggleFocusTimer = onToggleFocusTimer,
                onResetFocusTimer = onResetFocusTimer,
                modifier = Modifier
                  .weight(1.15f)
                  .fillMaxHeight(),
              )
            }
          } else {
            // Phone Portrait View: Left Page (0) = Notifications Only, Right Page (1) = All Other Controls
            val targetPage = if (activeSide == ControlPanelSide.NOTIFICATIONS) 0 else 1
            val pagerState = rememberPagerState(initialPage = targetPage, pageCount = { 2 })
            val scope = rememberCoroutineScope()

            LaunchedEffect(activeSide) {
              val desired = if (activeSide == ControlPanelSide.NOTIFICATIONS) 0 else 1
              if (pagerState.currentPage != desired) {
                pagerState.animateScrollToPage(desired)
              }
            }

            LaunchedEffect(pagerState.currentPage) {
              val side = if (pagerState.currentPage == 0) {
                ControlPanelSide.NOTIFICATIONS
              } else {
                ControlPanelSide.CONTROLS
              }
              if (side != activeSide) {
                onSideChange(side)
              }
            }

            Column(modifier = Modifier.fillMaxSize()) {
              // Left / Right Segmented Switcher
              Surface(
                shape = CircleShape,
                color = ObsidianGlassElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 20.dp),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  val leftSelected = pagerState.currentPage == 0
                  SideSwitcherSegment(
                    label = if (notifications.isNotEmpty()) {
                      "${strings.notificationsTab} (${notifications.size})"
                    } else {
                      strings.notificationsTab
                    },
                    icon = Icons.Rounded.Notifications,
                    selected = leftSelected,
                    onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("control_tab_notifications"),
                  )
                  SideSwitcherSegment(
                    label = strings.controlsTab,
                    icon = Icons.Rounded.Tune,
                    selected = !leftSelected,
                    onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("control_tab_controls"),
                  )
                }
              }

              Spacer(Modifier.height(10.dp))

              HorizontalPager(
                state = pagerState,
                modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth(),
              ) { page ->
                if (page == 0) {
                  NotificationsPane(
                    notifications = notifications,
                    accessGranted = notificationAccessGranted,
                    strings = strings,
                    onOpenAccessSettings = onOpenNotificationAccess,
                    onOpenNotification = onOpenNotification,
                    onDismissNotification = onDismissNotification,
                    onClearAll = onClearAllNotifications,
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(horizontal = 20.dp),
                  )
                } else {
                  ControlsPane(
                    state = state,
                    focusTimer = focusTimer,
                    strings = strings,
                    systemControl = systemControl,
                    onRequestBluetoothPermission = {
                      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                      }
                    },
                    onBrightnessChange = { onBrightnessChange(it, activity) },
                    onToggleFocusTimer = onToggleFocusTimer,
                    onResetFocusTimer = onResetFocusTimer,
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(horizontal = 20.dp),
                  )
                }
              }
            }
          }
        }

        // Bottom Swipe Handle Cue
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .width(46.dp)
              .height(5.dp)
              .clip(CircleShape)
              .background(TextSecondary.copy(alpha = 0.5f))
              .clickable { onDismiss() },
          )
        }
      }
    }
  }
}

@Composable
private fun SideSwitcherSegment(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .clip(CircleShape)
      .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
      modifier = Modifier.size(18.dp),
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = if (selected) MaterialTheme.colorScheme.onPrimary else TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun NotificationsPane(
  notifications: List<NotificationItem>,
  accessGranted: Boolean,
  strings: UiStrings,
  onOpenAccessSettings: () -> Unit,
  onOpenNotification: (NotificationItem) -> Unit,
  onDismissNotification: (String) -> Unit,
  onClearAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.NotificationsActive,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = strings.notificationsTitle,
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
        )
      }

      if (accessGranted && notifications.any { it.isClearable }) {
        TextButton(
          onClick = onClearAll,
          modifier = Modifier.testTag("clear_all_notifications_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteSweep,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = strings.clearAllNotifications,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    Spacer(Modifier.height(10.dp))

    if (!accessGranted) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianGlassElevated,
        border = androidx.compose.foundation.BorderStroke(
          1.dp,
          MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
        ),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(24.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsNone,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(30.dp),
            )
          }
          Text(
            text = strings.notificationAccessTitle,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center,
          )
          Text(
            text = strings.notificationAccessDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
          )
          Button(
            onClick = onOpenAccessSettings,
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("grant_notification_access_button"),
          ) {
            Text(strings.notificationAccessGrant)
          }
        }
      }
    } else if (notifications.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianGlassElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.padding(28.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.DoneAll,
            contentDescription = null,
            tint = StatusGood,
            modifier = Modifier.size(36.dp),
          )
          Text(
            text = strings.notificationsEmptyTitle,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center,
          )
          Text(
            text = strings.notificationsEmptyDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
          )
        }
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(
          items = notifications,
          key = { it.key },
        ) { item ->
          NotificationCard(
            item = item,
            ongoingBadge = strings.ongoingBadge,
            onClick = { onOpenNotification(item) },
            onDismiss = { onDismissNotification(item.key) },
          )
        }
      }
    }
  }
}

@Composable
private fun NotificationCard(
  item: NotificationItem,
  ongoingBadge: String,
  onClick: () -> Unit,
  onDismiss: () -> Unit,
) {
  val iconBitmap = remember(item.packageName, item.appIcon) {
    runCatching {
      item.appIcon?.toBitmap(width = 72, height = 72)?.asImageBitmap()
    }.getOrNull()
  }
  val timeText = remember(item.postTime) {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.postTime))
  }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = ObsidianGlassElevated,
    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("notification_card_${item.packageName}"),
  ) {
    Row(
      verticalAlignment = Alignment.Top,
      modifier = Modifier.padding(14.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(ObsidianSurfaceVariant),
      ) {
        if (iconBitmap != null) {
          Image(
            bitmap = iconBitmap,
            contentDescription = item.appName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.Notifications,
            contentDescription = item.appName,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Spacer(Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = item.appName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Text(
            text = "• $timeText",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
          if (item.isOngoing) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = ongoingBadge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        Spacer(Modifier.height(3.dp))
        Text(
          text = item.title,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (item.text.isNotEmpty()) {
          Spacer(Modifier.height(2.dp))
          Text(
            text = item.text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (item.isClearable) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(36.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Dismiss",
            tint = TextSecondary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun ControlsPane(
  state: ControlPanelState,
  focusTimer: FocusTimerState,
  strings: UiStrings,
  systemControl: SystemControlManager,
  onRequestBluetoothPermission: () -> Unit,
  onBrightnessChange: (Float) -> Unit,
  onToggleFocusTimer: () -> Unit,
  onResetFocusTimer: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Primary 2x2 Connectivity & Flashlight Grid
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      QuickToggleCard(
        title = strings.wifi,
        subtitle = if (state.wifiConnected) strings.on else strings.off,
        icon = if (state.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
        isActive = state.wifiConnected,
        onClick = { systemControl.openWifiPanel() },
        modifier = Modifier.weight(1f).testTag("wifi_tile"),
      )
      QuickToggleCard(
        title = strings.internet,
        subtitle = if (state.mobileDataActive) strings.on else strings.off,
        icon = Icons.Rounded.SignalCellularAlt,
        isActive = state.mobileDataActive,
        onClick = { systemControl.openInternetPanel() },
        modifier = Modifier.weight(1f).testTag("internet_tile"),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      QuickToggleCard(
        title = strings.bluetooth,
        subtitle = when {
          state.bluetoothPermissionNeeded -> strings.grantBtPermission
          state.bluetoothEnabled -> strings.on
          else -> strings.off
        },
        icon = if (state.bluetoothEnabled) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
        isActive = state.bluetoothEnabled,
        onClick = {
          if (state.bluetoothPermissionNeeded && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            onRequestBluetoothPermission()
          } else {
            systemControl.openBluetoothSettings()
          }
        },
        modifier = Modifier.weight(1f).testTag("bluetooth_tile"),
      )
      QuickToggleCard(
        title = strings.flashlight,
        subtitle = if (state.flashlightOn) strings.on else strings.off,
        icon = if (state.flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
        isActive = state.flashlightOn,
        activeColor = StatusWarning,
        onClick = { systemControl.toggleFlashlight() },
        modifier = Modifier.weight(1f).testTag("flashlight_tile"),
      )
    }

    // Secondary 4-Pill Quick Actions Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      val (ringerIcon, ringerLabel) = when (state.ringerMode) {
        AudioManager.RINGER_MODE_VIBRATE -> Icons.Rounded.Vibration to strings.soundModeVibrate
        AudioManager.RINGER_MODE_SILENT -> Icons.Rounded.NotificationsOff to strings.soundModeSilent
        else -> Icons.Rounded.NotificationsActive to strings.soundModeNormal
      }
      CompactStatusPill(
        label = ringerLabel,
        icon = ringerIcon,
        isActive = state.ringerMode == AudioManager.RINGER_MODE_NORMAL,
        onClick = { systemControl.cycleRingerMode() },
        modifier = Modifier.weight(1f).testTag("ringer_pill"),
      )
      CompactStatusPill(
        label = strings.autoRotate,
        icon = Icons.Rounded.ScreenRotation,
        isActive = state.autoRotateOn,
        onClick = { systemControl.toggleAutoRotate() },
        modifier = Modifier.weight(1f).testTag("autorotate_pill"),
      )
      CompactStatusPill(
        label = strings.location,
        icon = Icons.Rounded.LocationOn,
        isActive = state.locationEnabled,
        onClick = { systemControl.openLocationSettings() },
        modifier = Modifier.weight(1f).testTag("location_pill"),
      )
      CompactStatusPill(
        label = strings.airplaneMode,
        icon = Icons.Rounded.AirplanemodeActive,
        isActive = state.airplaneModeOn,
        onClick = { systemControl.openAirplaneSettings() },
        modifier = Modifier.weight(1f).testTag("airplane_pill"),
      )
    }

    // Brightness & Multi-Stream Volume Card
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = ObsidianGlassElevated,
      border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.BrightnessHigh,
              contentDescription = strings.brightness,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "${strings.brightness} (${(state.brightness * 100).toInt()}%)",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }
          if (!state.hasWriteSettings) {
            TextButton(onClick = { systemControl.openWriteSettingsAccess() }) {
              Text(
                text = strings.systemPermissionShort,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
        Slider(
          value = state.brightness,
          onValueChange = onBrightnessChange,
          valueRange = 0.05f..1f,
          colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
            inactiveTrackColor = ObsidianOutline,
          ),
          modifier = Modifier.testTag("brightness_slider"),
        )

        VolumeControlRow(
          label = strings.volumeMedia,
          icon = Icons.Rounded.VolumeUp,
          value = state.mediaVolume,
          max = state.mediaMax,
          onChange = { systemControl.setVolume(AudioManager.STREAM_MUSIC, it) },
          testTag = "volume_media_slider",
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          VolumeControlRow(
            label = strings.volumeRing,
            icon = Icons.Rounded.NotificationsActive,
            value = state.ringVolume,
            max = state.ringMax,
            onChange = { systemControl.setVolume(AudioManager.STREAM_RING, it) },
            modifier = Modifier.weight(1f),
            testTag = "volume_ring_slider",
          )
          VolumeControlRow(
            label = strings.volumeAlarm,
            icon = Icons.Rounded.Alarm,
            value = state.alarmVolume,
            max = state.alarmMax,
            onChange = { systemControl.setVolume(AudioManager.STREAM_ALARM, it) },
            modifier = Modifier.weight(1f),
            testTag = "volume_alarm_slider",
          )
        }
      }
    }

    // System Telemetry Trio (Battery, RAM, Storage)
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = ObsidianGlassElevated,
      border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        TelemetryMeter(
          title = strings.battery,
          valueText = "${state.batteryPercent}%",
          subText = if (state.isCharging) strings.charging else String.format(Locale.US, "%.1f°C", state.batteryTempC),
          progress = state.batteryPercent / 100f,
          icon = if (state.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
          accent = if (state.batteryPercent > 25) StatusGood else StatusWarning,
          onClick = { systemControl.openBatterySettings() },
          modifier = Modifier.weight(1f),
        )
        TelemetryMeter(
          title = strings.ram,
          valueText = String.format(Locale.US, "%.1fG", state.ramUsedGb),
          subText = String.format(Locale.US, "/ %.1f GB", state.ramTotalGb),
          progress = (state.ramUsedGb / state.ramTotalGb).coerceIn(0f, 1f),
          icon = Icons.Rounded.Memory,
          accent = MaterialTheme.colorScheme.primary,
          onClick = { systemControl.openSystemSettings() },
          modifier = Modifier.weight(1f),
        )
        TelemetryMeter(
          title = strings.storage,
          valueText = String.format(Locale.US, "%.0fG", state.storageUsedGb),
          subText = String.format(Locale.US, "/ %.0f GB", state.storageTotalGb),
          progress = (state.storageUsedGb / state.storageTotalGb).coerceIn(0f, 1f),
          icon = Icons.Rounded.Storage,
          accent = MaterialTheme.colorScheme.secondary,
          onClick = { systemControl.openSystemSettings() },
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Focus Timer Mini-Console & Quick Shortcuts
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = ObsidianGlassElevated,
      border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = strings.focusTimer,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            val mins = focusTimer.remainingSeconds / 60
            val secs = focusTimer.remainingSeconds % 60
            Text(
              text = String.format(Locale.US, "%02d:%02d", mins, secs),
              style = MaterialTheme.typography.displayMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
              onClick = onToggleFocusTimer,
              colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            ) {
              Icon(
                imageVector = if (focusTimer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(if (focusTimer.isRunning) strings.focusPause else strings.focusStart)
            }
            IconButton(
              onClick = onResetFocusTimer,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(ObsidianSurfaceVariant),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = strings.focusReset,
                tint = TextPrimary,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QuickActionLinkChip(
            label = strings.openDisplaySettings,
            icon = Icons.Rounded.BrightnessHigh,
            onClick = { systemControl.openDisplaySettings() },
            modifier = Modifier.weight(1f),
          )
          QuickActionLinkChip(
            label = strings.openSoundPanel,
            icon = Icons.Rounded.GraphicEq,
            onClick = { systemControl.openVolumePanel() },
            modifier = Modifier.weight(1f),
          )
          QuickActionLinkChip(
            label = strings.openBatterySettings,
            icon = Icons.Rounded.BatteryChargingFull,
            onClick = { systemControl.openBatterySettings() },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    Spacer(Modifier.height(6.dp))
  }
}

@Composable
private fun QuickToggleCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  isActive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  activeColor: Color? = null,
) {
  val bg = if (isActive) {
    (activeColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.22f)
  } else {
    ObsidianGlassElevated
  }
  val border = if (isActive) {
    (activeColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.7f)
  } else {
    ObsidianOutline.copy(alpha = 0.6f)
  }
  val iconTint = if (isActive) (activeColor ?: MaterialTheme.colorScheme.primary) else TextSecondary

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .clip(RoundedCornerShape(22.dp))
      .background(bg)
      .border(1.dp, border, RoundedCornerShape(22.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 14.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(42.dp)
        .clip(CircleShape)
        .background(iconTint.copy(alpha = 0.16f)),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = iconTint,
        modifier = Modifier.size(22.dp),
      )
    }
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelMedium,
        color = if (isActive) iconTint else TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CompactStatusPill(
  label: String,
  icon: ImageVector,
  isActive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tint = if (isActive) MaterialTheme.colorScheme.primary else TextSecondary
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .background(if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else ObsidianGlassElevated)
      .border(
        1.dp,
        if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else ObsidianOutline.copy(alpha = 0.5f),
        RoundedCornerShape(18.dp),
      )
      .clickable(onClick = onClick)
      .padding(vertical = 12.dp, horizontal = 4.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
    Spacer(Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun VolumeControlRow(
  label: String,
  icon: ImageVector,
  value: Int,
  max: Int,
  onChange: (Int) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(16.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = "$label ($value/$max)",
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Slider(
      value = value.toFloat(),
      onValueChange = { onChange(it.toInt()) },
      valueRange = 0f..max.toFloat().coerceAtLeast(1f),
      colors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.secondary,
        activeTrackColor = MaterialTheme.colorScheme.secondary,
        inactiveTrackColor = ObsidianOutline,
      ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun TelemetryMeter(
  title: String,
  valueText: String,
  subText: String,
  progress: Float,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .background(ObsidianSurfaceVariant.copy(alpha = 0.6f))
      .clickable(onClick = onClick)
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = accent,
        modifier = Modifier.size(16.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = valueText,
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      color = TextPrimary,
    )
    Text(
      text = subText,
      style = MaterialTheme.typography.labelSmall,
      color = TextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    LinearProgressIndicator(
      progress = { progress.coerceIn(0f, 1f) },
      color = accent,
      trackColor = ObsidianOutline,
      modifier = Modifier
        .fillMaxWidth()
        .height(5.dp)
        .clip(CircleShape),
    )
  }
}

@Composable
private fun QuickActionLinkChip(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(ObsidianSurfaceVariant)
      .clickable(onClick = onClick)
      .padding(horizontal = 8.dp, vertical = 10.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(16.dp),
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
