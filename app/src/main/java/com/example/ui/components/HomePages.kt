package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UiStrings
import com.example.model.AppCategory
import com.example.model.AppLanguage
import com.example.model.ControlPanelState
import com.example.model.FocusTimerState
import com.example.model.InstalledApp
import com.example.model.LauncherSettings
import com.example.model.QuickNote
import com.example.ui.theme.ObsidianGlass
import com.example.ui.theme.ObsidianGlassElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.StatusGood
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeMainPage(
  clockMillis: Long,
  controlState: ControlPanelState,
  notificationCount: Int,
  pinnedApps: List<InstalledApp>,
  settings: LauncherSettings,
  strings: UiStrings,
  onOpenNotifications: () -> Unit,
  onOpenControlPanel: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenDrawer: () -> Unit,
  onDoubleTapHome: () -> Unit,
  onAppClick: (InstalledApp) -> Unit,
  onAppLongClick: (InstalledApp) -> Unit,
) {
  val locale = if (settings.language == AppLanguage.SW) Locale("sw", "TZ") else Locale.getDefault()
  val timeText = remember(clockMillis) {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(clockMillis))
  }
  val dateText = remember(clockMillis, settings.language) {
    SimpleDateFormat("EEEE, d MMMM", locale).format(Date(clockMillis))
      .replaceFirstChar { it.uppercase() }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .pointerInput(settings.doubleTapAction) {
        detectTapGestures(onDoubleTap = { onDoubleTapHome() })
      }
      .padding(horizontal = 20.dp),
  ) {
    // Top Quick Bar: Left Notifications Pill + Right Control Panel & Studio Settings
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = ObsidianGlass,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
        modifier = Modifier
          .clickable { onOpenNotifications() }
          .testTag("notifications_pill_button"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        ) {
          Icon(
            imageVector = if (notificationCount > 0) Icons.Rounded.Notifications else Icons.Rounded.NotificationsNone,
            contentDescription = strings.notificationsTab,
            tint = if (notificationCount > 0) MaterialTheme.colorScheme.primary else TextSecondary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = if (notificationCount > 0) "${strings.notificationsTab} ($notificationCount)" else strings.notificationsTab,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = ObsidianGlass,
          border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
          modifier = Modifier
            .clickable { onOpenControlPanel() }
            .testTag("control_panel_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
          ) {
            Icon(
              imageVector = if (controlState.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
              contentDescription = strings.wifi,
              tint = if (controlState.wifiConnected) MaterialTheme.colorScheme.primary else TextSecondary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Icon(
              imageVector = if (controlState.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
              contentDescription = strings.battery,
              tint = if (controlState.batteryPercent > 20) StatusGood else StatusWarning,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = "${controlState.batteryPercent}%",
              style = MaterialTheme.typography.labelSmall,
              color = TextPrimary,
            )
            Spacer(Modifier.width(6.dp))
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = strings.controlPanelTitle,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
          }
        }

        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(ObsidianGlass)
            .testTag("settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = strings.settingsTitle,
            tint = TextPrimary,
          )
        }
      }
    }

    Spacer(Modifier.height(18.dp))

    // Expressive Clock & Date Hero
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp),
    ) {
      Text(
        text = timeText,
        style = MaterialTheme.typography.displayLarge,
        color = TextPrimary,
      )
      Text(
        text = dateText,
        style = MaterialTheme.typography.titleMedium,
        color = TextSecondary,
      )
      if (!controlState.nextAlarmText.isNullOrBlank()) {
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Alarm,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(15.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = controlState.nextAlarmText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.tertiary,
          )
        }
      }
    }

    Spacer(Modifier.height(16.dp))

    // Pinned Apps Grid
    if (pinnedApps.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianGlass,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.padding(24.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Apps,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
          )
          Spacer(Modifier.height(10.dp))
          Text(
            text = strings.pinnedAppsTitle,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = strings.pinnedAppsEmptyTip,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Spacer(Modifier.height(14.dp))
          FilledTonalButton(onClick = onOpenDrawer) {
            Text(strings.openDrawerButton)
          }
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(settings.gridColumns),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) {
        items(
          items = pinnedApps,
          key = { "${it.packageName}/${it.activityName}" },
        ) { app ->
          AppIconTile(
            app = app,
            shapeStyle = settings.iconShape,
            showLabel = settings.showIconLabels,
            onClick = { onAppClick(app) },
            onLongClick = { onAppLongClick(app) },
          )
        }
      }
    }

    // Quick Search Pill above Dock
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = ObsidianGlassElevated,
      border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.7f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 10.dp)
        .clickable { onOpenSearch() }
        .testTag("home_search_pill"),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = strings.searchHint,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
          text = strings.searchHint,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun TodayHubPage(
  controlState: ControlPanelState,
  focusTimer: FocusTimerState,
  quickNotes: List<QuickNote>,
  frequentApps: List<InstalledApp>,
  settings: LauncherSettings,
  strings: UiStrings,
  onOpenControlPanel: () -> Unit,
  onToggleFocusTimer: () -> Unit,
  onResetFocusTimer: () -> Unit,
  onSelectFocusPreset: (Int) -> Unit,
  onAddNote: (String) -> Unit,
  onToggleNote: (String) -> Unit,
  onDeleteNote: (String) -> Unit,
  onAppClick: (InstalledApp) -> Unit,
  onAppLongClick: (InstalledApp) -> Unit,
) {
  var noteDraft by remember { mutableStateOf("") }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.tabHub,
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
        )
        FilledTonalButton(onClick = onOpenControlPanel) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(strings.controlPanelTitle)
        }
      }
    }

    // Live System Telemetry Card
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianGlass,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            HubStatPill(
              icon = Icons.Rounded.BatteryStd,
              label = "${strings.battery}: ${controlState.batteryPercent}%",
              accent = StatusGood,
            )
            HubStatPill(
              icon = Icons.Rounded.Memory,
              label = String.format(Locale.US, "${strings.ram}: %.1f/%.1fG", controlState.ramUsedGb, controlState.ramTotalGb),
              accent = MaterialTheme.colorScheme.primary,
            )
            HubStatPill(
              icon = Icons.Rounded.Storage,
              label = String.format(Locale.US, "%.0f/%.0fG", controlState.storageUsedGb, controlState.storageTotalGb),
              accent = MaterialTheme.colorScheme.secondary,
            )
          }
          LinearProgressIndicator(
            progress = { (controlState.ramUsedGb / controlState.ramTotalGb).coerceIn(0f, 1f) },
            color = MaterialTheme.colorScheme.primary,
            trackColor = ObsidianOutline,
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(CircleShape),
          )
        }
      }
    }

    // Most Used Apps Carousel
    if (frequentApps.isNotEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = ObsidianGlass,
          border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.65f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(vertical = 14.dp)) {
            Text(
              text = strings.frequentApps,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
              contentPadding = PaddingValues(horizontal = 12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(
                items = frequentApps,
                key = { "${it.packageName}/${it.activityName}" },
              ) { app ->
                AppIconTile(
                  app = app,
                  shapeStyle = settings.iconShape,
                  showLabel = true,
                  iconSize = 50.dp,
                  onClick = { onAppClick(app) },
                  onLongClick = { onAppLongClick(app) },
                )
              }
            }
          }
        }
      }
    }

    // Focus Timer Widget
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianGlass,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.focusTimer,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf(5, 15, 25).forEach { mins ->
                val selected = focusTimer.presetMinutes == mins
                Surface(
                  shape = CircleShape,
                  color = if (selected) MaterialTheme.colorScheme.primary else ObsidianSurfaceVariant,
                  modifier = Modifier.clickable { onSelectFocusPreset(mins) },
                ) {
                  Text(
                    text = "${mins}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val mins = focusTimer.remainingSeconds / 60
            val secs = focusTimer.remainingSeconds % 60
            Text(
              text = String.format(Locale.US, "%02d:%02d", mins, secs),
              style = MaterialTheme.typography.displayMedium,
              color = MaterialTheme.colorScheme.primary,
            )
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
        }
      }
    }

    // Quick Notes Widget
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianGlass,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = strings.quickNotes,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            OutlinedTextField(
              value = noteDraft,
              onValueChange = { noteDraft = it },
              singleLine = true,
              placeholder = {
                Text(strings.addNoteHint, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
              },
              shape = RoundedCornerShape(16.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = ObsidianOutline,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
              modifier = Modifier.weight(1f).testTag("quick_note_input"),
            )
            IconButton(
              onClick = {
                if (noteDraft.isNotBlank()) {
                  onAddNote(noteDraft)
                  noteDraft = ""
                }
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary)
                .testTag("quick_note_add_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.addNoteAction,
                tint = MaterialTheme.colorScheme.onPrimary,
              )
            }
          }

          if (quickNotes.isEmpty()) {
            Text(
              text = strings.noNotesYet,
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
              modifier = Modifier.padding(vertical = 6.dp),
            )
          } else {
            quickNotes.forEach { note ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(ObsidianSurfaceVariant.copy(alpha = 0.55f))
                  .clickable { onToggleNote(note.id) }
                  .padding(horizontal = 10.dp, vertical = 6.dp),
              ) {
                Icon(
                  imageVector = if (note.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                  contentDescription = null,
                  tint = if (note.isDone) StatusGood else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                  text = note.text,
                  style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = if (note.isDone) TextDecoration.LineThrough else TextDecoration.None,
                  ),
                  color = if (note.isDone) TextSecondary else TextPrimary,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = { onDeleteNote(note.id) },
                  modifier = Modifier.size(36.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SmartFoldersPage(
  apps: List<InstalledApp>,
  settings: LauncherSettings,
  strings: UiStrings,
  onSelectCategoryInDrawer: (AppCategory) -> Unit,
  onAppClick: (InstalledApp) -> Unit,
  onAppLongClick: (InstalledApp) -> Unit,
) {
  val visibleApps = remember(apps, settings.hiddenPackages) {
    apps.filterNot { it.packageName in settings.hiddenPackages }
  }
  val grouped = remember(visibleApps) {
    AppCategory.entries
      .filter { it != AppCategory.ALL }
      .mapNotNull { cat ->
        val items = visibleApps.filter { it.category == cat }
        if (items.isEmpty()) null else cat to items
      }
  }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Text(
        text = strings.tabCategories,
        style = MaterialTheme.typography.headlineMedium,
        color = TextPrimary,
      )
    }

    items(
      items = grouped,
      key = { it.first.name },
    ) { (category, catApps) ->
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianGlass,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.categoryLabel(category),
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
            )
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.clickable { onSelectCategoryInDrawer(category) },
            ) {
              Text(
                text = "${catApps.size} ${strings.appsCountSuffix}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          Spacer(Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            catApps.take(4).forEach { app ->
              AppIconTile(
                app = app,
                shapeStyle = settings.iconShape,
                showLabel = settings.showIconLabels,
                iconSize = 50.dp,
                onClick = { onAppClick(app) },
                onLongClick = { onAppLongClick(app) },
                modifier = Modifier.weight(1f),
              )
            }
            repeat((4 - catApps.take(4).size).coerceAtLeast(0)) {
              Spacer(Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HubStatPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  accent: Color,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = accent,
      modifier = Modifier.size(16.dp),
    )
    Spacer(Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = TextPrimary,
    )
  }
}
