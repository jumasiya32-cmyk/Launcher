package com.example.ui.components

import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UiStrings
import com.example.model.AccentPalette
import com.example.model.AppLanguage
import com.example.model.DoubleTapAction
import com.example.model.IconShapeStyle
import com.example.model.InstalledApp
import com.example.model.LauncherSettings
import com.example.model.WallpaperOption
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianGlassElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun CustomizationStudioSheet(
  visible: Boolean,
  settings: LauncherSettings,
  installedApps: List<InstalledApp>,
  strings: UiStrings,
  onSelectWallpaper: (WallpaperOption, String?) -> Unit,
  onWallpaperEffectsChange: (Float, Float) -> Unit,
  onSelectAccent: (AccentPalette) -> Unit,
  onSelectIconShape: (IconShapeStyle) -> Unit,
  onSelectGridColumns: (Int) -> Unit,
  onToggleShowLabels: (Boolean) -> Unit,
  onSelectDoubleTap: (DoubleTapAction) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onUnhideApp: (String) -> Unit,
  onOpenDefaultLauncherSettings: () -> Unit,
  onDismiss: () -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }),
    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 3 }),
  ) {
    BackHandler(enabled = visible) { onDismiss() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val photoPickerLauncher = rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
      onResult = { uri: Uri? ->
        if (uri != null) {
          scope.launch {
            val savedPath = withContext(Dispatchers.IO) {
              runCatching {
                val target = File(context.filesDir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
                context.filesDir.listFiles { _, name -> name.startsWith("custom_wallpaper_") }
                  ?.forEach { it.delete() }
                context.contentResolver.openInputStream(uri)?.use { input ->
                  target.outputStream().use { output -> input.copyTo(output) }
                }
                Uri.fromFile(target).toString()
              }.getOrNull()
            }
            onSelectWallpaper(WallpaperOption.CUSTOM, savedPath ?: uri.toString())
          }
        }
      },
    )

    val hiddenAppsList = installedApps.filter { it.packageName in settings.hiddenPackages }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(ObsidianBlack.copy(alpha = 0.96f)),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .widthIn(max = 600.dp)
          .align(Alignment.TopCenter)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.settingsTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .background(ObsidianSurfaceVariant)
              .testTag("studio_close_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Close",
              tint = TextPrimary,
            )
          }
        }

        // Default Launcher Card
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
          ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.setDefaultLauncher,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                )
                Text(
                  text = strings.setDefaultLauncherDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                )
              }
            }
            Button(
              onClick = onOpenDefaultLauncherSettings,
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier.fillMaxWidth().testTag("set_default_launcher_button"),
            ) {
              Text(strings.setDefaultLauncher)
            }
          }
        }

        // Wallpaper Gallery + Dim/Blur
        StudioSectionCard(title = strings.wallpaperSection) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            WallpaperPreviewCard(
              label = strings.wallpaperLabel(WallpaperOption.AURORA),
              resId = R.drawable.img_wallpaper_aurora,
              selected = settings.wallpaperOption == WallpaperOption.AURORA,
              onClick = { onSelectWallpaper(WallpaperOption.AURORA, null) },
            )
            WallpaperPreviewCard(
              label = strings.wallpaperLabel(WallpaperOption.DUSK),
              resId = R.drawable.img_wallpaper_dusk,
              selected = settings.wallpaperOption == WallpaperOption.DUSK,
              onClick = { onSelectWallpaper(WallpaperOption.DUSK, null) },
            )
            WallpaperPreviewCard(
              label = strings.wallpaperLabel(WallpaperOption.PRISM),
              resId = R.drawable.img_wallpaper_prism,
              selected = settings.wallpaperOption == WallpaperOption.PRISM,
              onClick = { onSelectWallpaper(WallpaperOption.PRISM, null) },
            )
            // Custom Photo Picker tile
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .width(86.dp)
                .clickable {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                }
                .testTag("pick_custom_wallpaper_button"),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(width = 86.dp, height = 126.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .background(ObsidianSurfaceVariant)
                  .border(
                    width = if (settings.wallpaperOption == WallpaperOption.CUSTOM) 2.dp else 1.dp,
                    color = if (settings.wallpaperOption == WallpaperOption.CUSTOM) MaterialTheme.colorScheme.primary else ObsidianOutline,
                    shape = RoundedCornerShape(16.dp),
                  ),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AddPhotoAlternate,
                  contentDescription = strings.pickCustomPhoto,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(30.dp),
                )
              }
              Spacer(Modifier.height(6.dp))
              Text(
                text = strings.pickCustomPhoto,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
              )
            }
          }

          Spacer(Modifier.height(12.dp))
          Text(
            text = "${strings.wallpaperDim} (${(settings.wallpaperDim * 100).toInt()}%)",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          Slider(
            value = settings.wallpaperDim,
            onValueChange = { onWallpaperEffectsChange(it, settings.wallpaperBlur) },
            valueRange = 0f..0.75f,
            colors = SliderDefaults.colors(
              thumbColor = MaterialTheme.colorScheme.primary,
              activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
          )
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Text(
              text = "${strings.wallpaperBlur} (${settings.wallpaperBlur.toInt()}dp)",
              style = MaterialTheme.typography.labelMedium,
              color = TextSecondary,
            )
            Slider(
              value = settings.wallpaperBlur,
              onValueChange = { onWallpaperEffectsChange(settings.wallpaperDim, it) },
              valueRange = 0f..24f,
              colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.secondary,
                activeTrackColor = MaterialTheme.colorScheme.secondary,
              ),
            )
          }
        }

        // Accent Color Swatches
        StudioSectionCard(title = strings.accentSection) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            val swatches = buildList {
              add(AccentPalette.CYAN to CyanPrimary)
              add(AccentPalette.AMBER to AmberPrimary)
              add(AccentPalette.EMERALD to EmeraldPrimary)
              add(AccentPalette.VIOLET to VioletPrimary)
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(AccentPalette.DYNAMIC to Color(0xFFCBD5E1))
              }
            }
            swatches.forEach { (palette, color) ->
              val selected = settings.accentPalette == palette
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(color)
                  .border(
                    width = if (selected) 3.dp else 0.dp,
                    color = Color.White,
                    shape = CircleShape,
                  )
                  .clickable { onSelectAccent(palette) }
                  .testTag("accent_${palette.name}"),
              ) {
                if (selected) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = palette.name,
                    tint = ObsidianBlack,
                  )
                }
              }
            }
          }
        }

        // Icon Shape, Grid & Labels
        StudioSectionCard(title = strings.iconShapeSection) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            IconShapeStyle.entries.forEach { shape ->
              FilterChip(
                selected = settings.iconShape == shape,
                onClick = { onSelectIconShape(shape) },
                label = { Text(strings.shapeLabel(shape)) },
              )
            }
          }

          Spacer(Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.gridColumnsLabel,
              style = MaterialTheme.typography.bodyLarge,
              color = TextPrimary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(4, 5).forEach { cols ->
                FilterChip(
                  selected = settings.gridColumns == cols,
                  onClick = { onSelectGridColumns(cols) },
                  label = { Text("${cols}x") },
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.showLabelsLabel,
              style = MaterialTheme.typography.bodyLarge,
              color = TextPrimary,
            )
            Switch(
              checked = settings.showIconLabels,
              onCheckedChange = onToggleShowLabels,
            )
          }
        }

        // Double Tap Gesture & Language
        StudioSectionCard(title = strings.doubleTapSection) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            DoubleTapAction.entries.forEach { action ->
              FilterChip(
                selected = settings.doubleTapAction == action,
                onClick = { onSelectDoubleTap(action) },
                label = { Text(strings.doubleTapLabel(action)) },
              )
            }
          }

          Spacer(Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = strings.languageSection,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilterChip(
                selected = settings.language == AppLanguage.SW,
                onClick = { onSelectLanguage(AppLanguage.SW) },
                label = { Text("Kiswahili") },
              )
              FilterChip(
                selected = settings.language == AppLanguage.EN,
                onClick = { onSelectLanguage(AppLanguage.EN) },
                label = { Text("English") },
              )
            }
          }
        }

        // Hidden Apps Manager
        StudioSectionCard(title = strings.hiddenAppsSection) {
          if (hiddenAppsList.isEmpty()) {
            Text(
              text = strings.noHiddenApps,
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              hiddenAppsList.forEach { app ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                  )
                  TextButton(onClick = { onUnhideApp(app.packageName) }) {
                    Icon(
                      imageVector = Icons.Rounded.Visibility,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(strings.unhide)
                  }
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
private fun StudioSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = ObsidianGlassElevated,
    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
      Spacer(Modifier.height(10.dp))
      content()
    }
  }
}

@Composable
private fun WallpaperPreviewCard(
  label: String,
  resId: Int,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(86.dp)
      .clickable(onClick = onClick),
  ) {
    Box(
      modifier = Modifier
        .size(width = 86.dp, height = 126.dp)
        .clip(RoundedCornerShape(16.dp))
        .border(
          width = if (selected) 2.5.dp else 1.dp,
          color = if (selected) MaterialTheme.colorScheme.primary else ObsidianOutline,
          shape = RoundedCornerShape(16.dp),
        ),
    ) {
      Image(
        painter = painterResource(id = resId),
        contentDescription = label,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      if (selected) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(6.dp)
            .size(22.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        ) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = ObsidianBlack,
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }
    Spacer(Modifier.height(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) MaterialTheme.colorScheme.primary else TextPrimary,
    )
  }
}
