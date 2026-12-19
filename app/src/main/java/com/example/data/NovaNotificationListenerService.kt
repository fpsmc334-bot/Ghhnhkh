package com.example.data

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.model.NovaNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Optional NotificationListenerService powering real notification previews
 * inside the Dynamic Island and Lock Screen Companion when granted by the user.
 */
class NovaNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
        refreshActive()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        _isConnected.value = false
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        refreshActive()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        refreshActive()
    }

    private fun refreshActive() {
        val list = try {
            activeNotifications
                ?.filterNot { it.isOngoing && it.notification.extras.getCharSequence("android.text").isNullOrBlank() }
                ?.sortedByDescending { it.postTime }
                ?.take(8)
                ?.map { sbn ->
                    val extras = sbn.notification.extras
                    val title = extras.getCharSequence("android.title")?.toString().orEmpty()
                    val text = extras.getCharSequence("android.text")?.toString().orEmpty()
                    val appName = try {
                        packageManager.getApplicationLabel(
                            packageManager.getApplicationInfo(sbn.packageName, 0)
                        ).toString()
                    } catch (_: Exception) {
                        sbn.packageName.substringAfterLast('.')
                    }
                    NovaNotification(
                        key = sbn.key,
                        packageName = sbn.packageName,
                        appName = appName,
                        title = title.ifBlank { appName },
                        text = text,
                        postTime = sbn.postTime
                    )
                }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        _notifications.value = list
    }

    companion object {
        private val _notifications = MutableStateFlow<List<NovaNotification>>(emptyList())
        val notifications: StateFlow<List<NovaNotification>> = _notifications.asStateFlow()

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    }
}
