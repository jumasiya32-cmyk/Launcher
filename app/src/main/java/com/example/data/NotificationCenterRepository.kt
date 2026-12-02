package com.example.data

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import com.example.model.NotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

object NotificationBridge {
  private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
  val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

  private val _listenerConnected = MutableStateFlow(false)
  val listenerConnected: StateFlow<Boolean> = _listenerConnected.asStateFlow()

  private var serviceRef: WeakReference<NuruNotificationListenerService>? = null

  internal fun attach(service: NuruNotificationListenerService) {
    serviceRef = WeakReference(service)
    _listenerConnected.value = true
  }

  internal fun detach() {
    serviceRef = null
    _listenerConnected.value = false
  }

  internal fun updateNotifications(items: List<NotificationItem>) {
    _notifications.value = items
  }

  fun isAccessGranted(context: Context): Boolean {
    return runCatching {
      NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
    }.getOrDefault(false)
  }

  fun openNotificationAccessSettings(context: Context) {
    runCatching {
      context.startActivity(
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      )
    }.onFailure {
      runCatching {
        context.startActivity(
          Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
      }
    }
  }

  fun refreshFromService() {
    serviceRef?.get()?.syncActiveNotifications()
  }

  fun openNotification(item: NotificationItem): Boolean {
    val launched = runCatching {
      item.contentIntent?.send()
      item.contentIntent != null
    }.getOrDefault(false)
    if (launched && item.isClearable) {
      dismissNotification(item.key)
    }
    return launched
  }

  fun dismissNotification(key: String) {
    runCatching {
      serviceRef?.get()?.cancelNotification(key)
    }
  }

  fun clearAllNotifications() {
    val service = serviceRef?.get() ?: return
    runCatching {
      _notifications.value
        .filter { it.isClearable }
        .forEach { service.cancelNotification(it.key) }
    }
  }
}

class NuruNotificationListenerService : NotificationListenerService() {

  private val appMetaCache = HashMap<String, Pair<String, Drawable?>>()

  override fun onListenerConnected() {
    super.onListenerConnected()
    NotificationBridge.attach(this)
    syncActiveNotifications()
  }

  override fun onListenerDisconnected() {
    super.onListenerDisconnected()
    NotificationBridge.detach()
  }

  override fun onNotificationPosted(sbn: StatusBarNotification?) {
    super.onNotificationPosted(sbn)
    syncActiveNotifications()
  }

  override fun onNotificationRemoved(sbn: StatusBarNotification?) {
    super.onNotificationRemoved(sbn)
    syncActiveNotifications()
  }

  fun syncActiveNotifications() {
    val active = runCatching { activeNotifications }.getOrNull() ?: return
    val selfPkg = packageName
    val items = active
      .asSequence()
      .filter { it.packageName != selfPkg }
      .filter { sbn ->
        val flags = sbn.notification.flags
        (flags and Notification.FLAG_GROUP_SUMMARY) == 0
      }
      .mapNotNull { sbn ->
        runCatching {
          val extras = sbn.notification.extras
          val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
          val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()
          val plainText = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
          val subText = extras?.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()
          val body = when {
            bigText.isNotEmpty() -> bigText
            plainText.isNotEmpty() -> plainText
            else -> subText
          }
          val (appName, appIcon) = resolveAppMeta(sbn.packageName)
          if (title.isEmpty() && body.isEmpty()) return@mapNotNull null
          NotificationItem(
            key = sbn.key,
            packageName = sbn.packageName,
            appName = appName,
            title = title.ifEmpty { appName },
            text = body,
            postTime = sbn.postTime,
            isClearable = sbn.isClearable,
            isOngoing = sbn.isOngoing,
            appIcon = appIcon,
            contentIntent = sbn.notification.contentIntent,
          )
        }.getOrNull()
      }
      .sortedByDescending { it.postTime }
      .toList()

    NotificationBridge.updateNotifications(items)
  }

  private fun resolveAppMeta(pkg: String): Pair<String, Drawable?> {
    appMetaCache[pkg]?.let { return it }
    val pm = packageManager
    val resolved = runCatching {
      val info = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
      } else {
        @Suppress("DEPRECATION")
        pm.getApplicationInfo(pkg, 0)
      }
      val label = pm.getApplicationLabel(info).toString()
      val icon = runCatching { pm.getApplicationIcon(info) }.getOrNull()
      label to icon
    }.getOrDefault(pkg to null)
    appMetaCache[pkg] = resolved
    return resolved
  }
}
