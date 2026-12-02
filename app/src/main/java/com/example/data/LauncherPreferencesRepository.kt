package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentPalette
import com.example.model.AppLanguage
import com.example.model.DoubleTapAction
import com.example.model.IconShapeStyle
import com.example.model.LauncherSettings
import com.example.model.QuickNote
import com.example.model.WallpaperOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "nuru_launcher_prefs")

class LauncherPreferencesRepository(private val context: Context) {

  private object Keys {
    val WALLPAPER_OPTION = stringPreferencesKey("wallpaper_option")
    val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
    val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
    val WALLPAPER_BLUR = floatPreferencesKey("wallpaper_blur")
    val ICON_SHAPE = stringPreferencesKey("icon_shape")
    val GRID_COLUMNS = intPreferencesKey("grid_columns")
    val SHOW_LABELS = booleanPreferencesKey("show_labels")
    val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
    val DOUBLE_TAP_ACTION = stringPreferencesKey("double_tap_action")
    val LANGUAGE = stringPreferencesKey("language")
    val PINNED_PACKAGES = stringPreferencesKey("pinned_packages_json")
    val DOCK_PACKAGES = stringPreferencesKey("dock_packages_json")
    val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
    val INITIALIZED_DEFAULTS = booleanPreferencesKey("initialized_defaults")
    val QUICK_NOTES = stringPreferencesKey("quick_notes_json")
    val LAUNCH_COUNTS = stringPreferencesKey("launch_counts_json")
  }

  val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data.map { prefs ->
    LauncherSettings(
      wallpaperOption = enumValueOrDefault(prefs[Keys.WALLPAPER_OPTION], WallpaperOption.AURORA),
      customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
      wallpaperDim = prefs[Keys.WALLPAPER_DIM] ?: 0.25f,
      wallpaperBlur = prefs[Keys.WALLPAPER_BLUR] ?: 0f,
      iconShape = enumValueOrDefault(prefs[Keys.ICON_SHAPE], IconShapeStyle.SQUIRCLE),
      gridColumns = prefs[Keys.GRID_COLUMNS] ?: 4,
      showIconLabels = prefs[Keys.SHOW_LABELS] ?: true,
      accentPalette = enumValueOrDefault(prefs[Keys.ACCENT_PALETTE], AccentPalette.CYAN),
      doubleTapAction = enumValueOrDefault(prefs[Keys.DOUBLE_TAP_ACTION], DoubleTapAction.CONTROL_PANEL),
      language = enumValueOrDefault(prefs[Keys.LANGUAGE], AppLanguage.SW),
      pinnedPackages = decodeStringList(prefs[Keys.PINNED_PACKAGES]),
      dockPackages = decodeStringList(prefs[Keys.DOCK_PACKAGES]),
      hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
      hasInitializedDefaults = prefs[Keys.INITIALIZED_DEFAULTS] ?: false,
    )
  }

  val quickNotesFlow: Flow<List<QuickNote>> = context.launcherDataStore.data.map { prefs ->
    decodeNotes(prefs[Keys.QUICK_NOTES])
  }

  val launchCountsFlow: Flow<Map<String, Int>> = context.launcherDataStore.data.map { prefs ->
    decodeLaunchCounts(prefs[Keys.LAUNCH_COUNTS])
  }

  suspend fun initializeDefaultPinsIfNeeded(
    defaultPinned: List<String>,
    defaultDock: List<String>,
  ) {
    context.launcherDataStore.edit { prefs ->
      if (prefs[Keys.INITIALIZED_DEFAULTS] != true) {
        prefs[Keys.PINNED_PACKAGES] = encodeStringList(defaultPinned)
        prefs[Keys.DOCK_PACKAGES] = encodeStringList(defaultDock)
        prefs[Keys.INITIALIZED_DEFAULTS] = true
      }
    }
  }

  suspend fun updateWallpaper(option: WallpaperOption, customUri: String? = null) {
    context.launcherDataStore.edit { prefs ->
      prefs[Keys.WALLPAPER_OPTION] = option.name
      if (customUri != null) {
        prefs[Keys.CUSTOM_WALLPAPER_URI] = customUri
      }
    }
  }

  suspend fun updateWallpaperEffects(dim: Float, blur: Float) {
    context.launcherDataStore.edit { prefs ->
      prefs[Keys.WALLPAPER_DIM] = dim.coerceIn(0f, 0.75f)
      prefs[Keys.WALLPAPER_BLUR] = blur.coerceIn(0f, 24f)
    }
  }

  suspend fun updateIconShape(shape: IconShapeStyle) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.ICON_SHAPE] = shape.name }
  }

  suspend fun updateGridColumns(columns: Int) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.GRID_COLUMNS] = columns.coerceIn(4, 5) }
  }

  suspend fun updateShowLabels(show: Boolean) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.SHOW_LABELS] = show }
  }

  suspend fun updateAccentPalette(palette: AccentPalette) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.ACCENT_PALETTE] = palette.name }
  }

  suspend fun updateDoubleTapAction(action: DoubleTapAction) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.DOUBLE_TAP_ACTION] = action.name }
  }

  suspend fun updateLanguage(language: AppLanguage) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.LANGUAGE] = language.name }
  }

  suspend fun togglePinPackage(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val current = decodeStringList(prefs[Keys.PINNED_PACKAGES]).toMutableList()
      if (current.contains(packageName)) {
        current.remove(packageName)
      } else {
        current.add(packageName)
      }
      prefs[Keys.PINNED_PACKAGES] = encodeStringList(current)
    }
  }

  suspend fun toggleDockPackage(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val current = decodeStringList(prefs[Keys.DOCK_PACKAGES]).toMutableList()
      if (current.contains(packageName)) {
        current.remove(packageName)
      } else if (current.size < 4) {
        current.add(packageName)
      } else {
        current[current.lastIndex] = packageName
      }
      prefs[Keys.DOCK_PACKAGES] = encodeStringList(current)
    }
  }

  suspend fun setHidden(packageName: String, hidden: Boolean) {
    context.launcherDataStore.edit { prefs ->
      val current = (prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()).toMutableSet()
      if (hidden) {
        current.add(packageName)
        val pinned = decodeStringList(prefs[Keys.PINNED_PACKAGES]).filterNot { it == packageName }
        prefs[Keys.PINNED_PACKAGES] = encodeStringList(pinned)
      } else {
        current.remove(packageName)
      }
      prefs[Keys.HIDDEN_PACKAGES] = current
    }
  }

  suspend fun incrementLaunchCount(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val map = decodeLaunchCounts(prefs[Keys.LAUNCH_COUNTS]).toMutableMap()
      map[packageName] = (map[packageName] ?: 0) + 1
      prefs[Keys.LAUNCH_COUNTS] = encodeLaunchCounts(map)
    }
  }

  suspend fun saveNotes(notes: List<QuickNote>) {
    context.launcherDataStore.edit { prefs ->
      prefs[Keys.QUICK_NOTES] = encodeNotes(notes)
    }
  }

  private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
    if (raw.isNullOrBlank()) return default
    return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
  }

  private fun encodeStringList(items: List<String>): String =
    JSONArray(items).toString()

  private fun decodeStringList(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val item = arr.optString(i)
          if (item.isNotBlank()) add(item)
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeNotes(notes: List<QuickNote>): String {
    val arr = JSONArray()
    notes.forEach { note ->
      arr.put(
        JSONObject().apply {
          put("id", note.id)
          put("text", note.text)
          put("isDone", note.isDone)
          put("createdAt", note.createdAt)
        }
      )
    }
    return arr.toString()
  }

  private fun decodeNotes(raw: String?): List<QuickNote> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          add(
            QuickNote(
              id = obj.optString("id"),
              text = obj.optString("text"),
              isDone = obj.optBoolean("isDone", false),
              createdAt = obj.optLong("createdAt", 0L),
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeLaunchCounts(counts: Map<String, Int>): String {
    val obj = JSONObject()
    counts.forEach { (k, v) -> obj.put(k, v) }
    return obj.toString()
  }

  private fun decodeLaunchCounts(raw: String?): Map<String, Int> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(raw)
      buildMap {
        val keys = obj.keys()
        while (keys.hasNext()) {
          val key = keys.next()
          put(key, obj.optInt(key, 0))
        }
      }
    }.getOrDefault(emptyMap())
  }
}
