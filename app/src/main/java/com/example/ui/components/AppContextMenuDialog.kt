package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.UiStrings
import com.example.model.InstalledApp
import com.example.model.LauncherSettings
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AppContextMenuDialog(
  app: InstalledApp?,
  settings: LauncherSettings,
  strings: UiStrings,
  onLaunch: (InstalledApp) -> Unit,
  onTogglePin: (String) -> Unit,
  onToggleDock: (String) -> Unit,
  onToggleHide: (String, Boolean) -> Unit,
  onAppInfo: (String) -> Unit,
  onUninstall: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  if (app == null) return

  val isPinned = app.packageName in settings.pinnedPackages
  val isDocked = app.packageName in settings.dockPackages
  val isHidden = app.packageName in settings.hiddenPackages

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    shape = RoundedCornerShape(24.dp),
    title = {
      Column {
        Text(
          text = app.label,
          style = MaterialTheme.typography.headlineSmall,
          color = TextPrimary,
        )
        Text(
          text = app.packageName,
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
      }
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        ContextMenuRow(
          label = strings.launchApp,
          icon = Icons.Rounded.OpenInNew,
          onClick = {
            onLaunch(app)
            onDismiss()
          },
        )
        ContextMenuRow(
          label = if (isPinned) strings.unpinFromHome else strings.pinToHome,
          icon = Icons.Rounded.PushPin,
          onClick = {
            onTogglePin(app.packageName)
            onDismiss()
          },
        )
        ContextMenuRow(
          label = if (isDocked) strings.removeFromDock else strings.addToDock,
          icon = Icons.Rounded.Dock,
          onClick = {
            onToggleDock(app.packageName)
            onDismiss()
          },
        )
        ContextMenuRow(
          label = if (isHidden) strings.unhide else strings.hideApp,
          icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
          onClick = {
            onToggleHide(app.packageName, !isHidden)
            onDismiss()
          },
        )
        HorizontalDivider(
          color = ObsidianOutline.copy(alpha = 0.5f),
          modifier = Modifier.padding(vertical = 6.dp),
        )
        ContextMenuRow(
          label = strings.appInfo,
          icon = Icons.Rounded.Info,
          onClick = {
            onAppInfo(app.packageName)
            onDismiss()
          },
        )
        if (!app.isSystemApp) {
          ContextMenuRow(
            label = strings.uninstallApp,
            icon = Icons.Rounded.DeleteOutline,
            tint = StatusCritical,
            onClick = {
              onUninstall(app.packageName)
              onDismiss()
            },
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("OK", color = MaterialTheme.colorScheme.primary)
      }
    },
  )
}

@Composable
private fun ContextMenuRow(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  tint: Color = TextPrimary,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 8.dp, vertical = 12.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (tint == TextPrimary) MaterialTheme.colorScheme.primary else tint,
      modifier = Modifier.size(20.dp),
    )
    Spacer(Modifier.width(14.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      color = tint,
    )
  }
}
