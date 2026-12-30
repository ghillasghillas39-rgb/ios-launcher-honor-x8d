package com.ioslauncher.app.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.ui.graphics.asImageBitmap
import com.ioslauncher.app.data.AppRepository
import com.ioslauncher.app.model.IosNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class IosNotificationListener : NotificationListenerService() {

    companion object {
        private val _notifications = MutableStateFlow<List<IosNotification>>(emptyList())
        val notifications: StateFlow<List<IosNotification>> = _notifications.asStateFlow()

        private val _latestBanner = MutableStateFlow<IosNotification?>(null)
        val latestBanner: StateFlow<IosNotification?> = _latestBanner.asStateFlow()

        private var instance: IosNotificationListener? = null

        fun isPermissionGranted(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val flat = ComponentName(context, IosNotificationListener::class.java).flattenToString()
            return enabled.contains(flat)
        }

        fun dismissNotification(key: String) {
            try {
                instance?.cancelNotification(key)
            } catch (_: Exception) {
            }
            _notifications.value = _notifications.value.filterNot { it.key == key }
        }

        fun clearAll() {
            try {
                instance?.cancelAllNotifications()
            } catch (_: Exception) {
            }
            _notifications.value = emptyList()
        }

        fun clearBanner() {
            _latestBanner.value = null
        }

        fun refresh() {
            instance?.refreshActiveNotifications()
        }

        fun addDemoNotifications() {
            if (_notifications.value.isNotEmpty()) return
            val now = System.currentTimeMillis()
            _notifications.value = listOf(
                IosNotification(
                    key = "demo_1",
                    packageName = "com.whatsapp",
                    appName = "WhatsApp",
                    title = "أحمد",
                    text = "هلا والله! شفت اللانشر الجديد على جهازك Honor X8d؟",
                    timestamp = now - 2 * 60_000L
                ),
                IosNotification(
                    key = "demo_2",
                    packageName = "com.android.mms",
                    appName = "Messages",
                    title = "Messages",
                    text = "مرحباً بك في iOS Launcher — اسحب للأعلى لفتح الشاشة الرئيسية",
                    timestamp = now - 8 * 60_000L
                ),
                IosNotification(
                    key = "demo_3",
                    packageName = "com.ioslauncher.app",
                    appName = "iOS Launcher",
                    title = "تفعيل الإشعارات الحقيقية",
                    text = "من الإعدادات فعّل صلاحية قراءة الإشعارات لعرض إشعارات تطبيقاتك هنا",
                    timestamp = now - 15 * 60_000L
                )
            )
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        refreshActiveNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        instance = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val item = toIosNotification(sbn) ?: return
        if (!item.isOngoing && item.text.isNotBlank()) {
            _latestBanner.value = item
        }
        refreshActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshActiveNotifications()
    }

    private fun refreshActiveNotifications() {
        val active = try {
            activeNotifications ?: emptyArray()
        } catch (_: Exception) {
            emptyArray()
        }
        val mapped = active
            .mapNotNull { toIosNotification(it) }
            .sortedByDescending { it.timestamp }
        _notifications.value = mapped
    }

    private fun toIosNotification(sbn: StatusBarNotification): IosNotification? {
        val extras = sbn.notification.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim() ?: ""
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim() ?: ""

        if (title.isEmpty() && text.isEmpty()) return null
        if (sbn.packageName == packageName && text.isEmpty()) return null

        val pm = applicationContext.packageManager
        val appName = try {
            val info = pm.getApplicationInfo(sbn.packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            sbn.packageName.substringAfterLast('.')
        }

        val icon = try {
            val drawable = pm.getApplicationIcon(sbn.packageName)
            AppRepository.drawableToBitmap(drawable, 96).asImageBitmap()
        } catch (_: Exception) {
            null
        }

        return IosNotification(
            key = sbn.key,
            packageName = sbn.packageName,
            appName = appName,
            title = title.ifEmpty { appName },
            text = text,
            timestamp = sbn.postTime,
            icon = icon,
            isOngoing = sbn.isOngoing
        )
    }
}
