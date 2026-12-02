package com.example.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import com.example.model.AppCategory
import com.example.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {

  private val packageManager: PackageManager = context.packageManager

  suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
    val intent = Intent(Intent.ACTION_MAIN).apply {
      addCategory(Intent.CATEGORY_LAUNCHER)
    }
    val resolveInfos: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      packageManager.queryIntentActivities(
        intent,
        PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()),
      )
    } else {
      @Suppress("DEPRECATION")
      packageManager.queryIntentActivities(intent, 0)
    }

    val selfPackage = context.packageName
    resolveInfos
      .asSequence()
      .filter { it.activityInfo != null && it.activityInfo.packageName != selfPackage }
      .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
      .mapNotNull { info ->
        runCatching {
          val appInfo = info.activityInfo.applicationInfo
          val label = info.loadLabel(packageManager)?.toString()?.trim()
            ?.takeIf { it.isNotEmpty() } ?: appInfo.packageName
          val icon = runCatching { info.loadIcon(packageManager) }.getOrNull()
          val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
          InstalledApp(
            packageName = info.activityInfo.packageName,
            activityName = info.activityInfo.name,
            label = label,
            icon = icon,
            category = classifyApp(appInfo, label),
            isSystemApp = isSystem,
          )
        }.getOrNull()
      }
      .sortedBy { it.label.lowercase() }
      .toList()
  }

  fun packageChangesFlow(): Flow<Unit> = callbackFlow {
    val receiver = object : BroadcastReceiver() {
      override fun onReceive(ctx: Context?, intent: Intent?) {
        trySend(Unit)
      }
    }
    val filter = IntentFilter().apply {
      addAction(Intent.ACTION_PACKAGE_ADDED)
      addAction(Intent.ACTION_PACKAGE_REMOVED)
      addAction(Intent.ACTION_PACKAGE_CHANGED)
      addAction(Intent.ACTION_PACKAGE_REPLACED)
      addDataScheme("package")
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
    } else {
      @Suppress("UnspecifiedRegisterReceiverFlag")
      context.registerReceiver(receiver, filter)
    }
    awaitClose {
      runCatching { context.unregisterReceiver(receiver) }
    }
  }

  fun launchApp(app: InstalledApp): Boolean {
    return runCatching {
      val component = ComponentName(app.packageName, app.activityName)
      val intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
        setComponent(component)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
      }
      context.startActivity(intent)
      true
    }.getOrElse {
      runCatching {
        val fallback = packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (fallback != null) {
          context.startActivity(fallback)
          true
        } else {
          false
        }
      }.getOrDefault(false)
    }
  }

  fun openAppInfo(packageName: String) {
    runCatching {
      val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }
  }

  fun uninstallApp(packageName: String) {
    runCatching {
      val intent = Intent(Intent.ACTION_DELETE).apply {
        data = Uri.parse("package:$packageName")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }
  }

  fun launchDialer() {
    runCatching {
      val intent = Intent(Intent.ACTION_DIAL).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }
  }

  fun launchCamera() {
    runCatching {
      val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      if (intent.resolveActivity(packageManager) != null) {
        context.startActivity(intent)
      } else {
        val fallback = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallback)
      }
    }
  }

  fun launchBrowserOrSearch(query: String? = null) {
    runCatching {
      val url = if (query.isNullOrBlank()) {
        "https://www.google.com"
      } else {
        "https://www.google.com/search?q=${Uri.encode(query)}"
      }
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }
  }

  fun openHomeLauncherSettings() {
    runCatching {
      val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }.onFailure {
      runCatching {
        val fallback = Intent(Settings.ACTION_SETTINGS).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallback)
      }
    }
  }

  private fun classifyApp(appInfo: ApplicationInfo, label: String): AppCategory {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      when (appInfo.category) {
        ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
        ApplicationInfo.CATEGORY_AUDIO,
        ApplicationInfo.CATEGORY_VIDEO,
        ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
        ApplicationInfo.CATEGORY_SOCIAL,
        ApplicationInfo.CATEGORY_NEWS -> return AppCategory.COMMUNICATION
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
        ApplicationInfo.CATEGORY_MAPS,
        ApplicationInfo.CATEGORY_ACCESSIBILITY -> return AppCategory.TOOLS
      }
    }
    val pkg = appInfo.packageName.lowercase()
    val name = label.lowercase()
    return when {
      listOf("whatsapp", "telegram", "signal", "messenger", "dialer", "phone", "contacts", "sms", "mms", "mail", "gmail", "chat", "instagram", "facebook", "twitter", "x.").any { pkg.contains(it) || name.contains(it) } ->
        AppCategory.COMMUNICATION
      listOf("youtube", "music", "spotify", "video", "gallery", "photos", "camera", "media", "vlc", "netflix", "podcast", "radio").any { pkg.contains(it) || name.contains(it) } ->
        AppCategory.MEDIA
      listOf("docs", "sheets", "drive", "notes", "keep", "calendar", "clock", "office", "notion", "pdf", "files", "tasks").any { pkg.contains(it) || name.contains(it) } ->
        AppCategory.PRODUCTIVITY
      listOf("settings", "calculator", "browser", "chrome", "webview", "compass", "maps", "translate", "terminal", "adb", "studio").any { pkg.contains(it) || name.contains(it) } ->
        AppCategory.TOOLS
      listOf("game", "play.games", "unity", "puzzle", "chess").any { pkg.contains(it) || name.contains(it) } ->
        AppCategory.GAMES
      else -> AppCategory.OTHER
    }
  }
}
