package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.model.AccentPalette

private fun paletteColorScheme(palette: AccentPalette): ColorScheme {
  val (primary, onPrimary, container, secondary, tertiary) = when (palette) {
    AccentPalette.CYAN, AccentPalette.DYNAMIC ->
      listOf(CyanPrimary, CyanOnPrimary, CyanContainer, CyanSecondary, CyanTertiary)
    AccentPalette.AMBER ->
      listOf(AmberPrimary, AmberOnPrimary, AmberContainer, AmberSecondary, AmberTertiary)
    AccentPalette.EMERALD ->
      listOf(EmeraldPrimary, EmeraldOnPrimary, EmeraldContainer, EmeraldSecondary, EmeraldTertiary)
    AccentPalette.VIOLET ->
      listOf(VioletPrimary, VioletOnPrimary, VioletContainer, VioletSecondary, VioletTertiary)
  }

  return darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = container,
    onPrimaryContainer = TextPrimary,
    secondary = secondary,
    onSecondary = ObsidianBlack,
    secondaryContainer = ObsidianSurfaceVariant,
    onSecondaryContainer = TextPrimary,
    tertiary = tertiary,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianOutline,
    error = StatusCritical,
  )
}

@Composable
fun NuruLauncherTheme(
  accentPalette: AccentPalette = AccentPalette.CYAN,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val colorScheme =
    if (accentPalette == AccentPalette.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      dynamicDarkColorScheme(context).copy(
        background = ObsidianBlack,
        surface = ObsidianSurface,
        surfaceVariant = ObsidianSurfaceVariant,
      )
    } else {
      paletteColorScheme(accentPalette)
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = NuruTypography,
    content = content,
  )
}
