package com.example.media

import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Enables Android MediaSessionManager to read the active external media session
 * (Spotify, YouTube Music, Apple Music, browser audio, etc.) when the user grants
 * Notification Access in system settings.
 */
class OsosMediaListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        sendBroadcast(Intent("com.example.osos.MEDIA_SESSION_REFRESH").setPackage(packageName))
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Lightweight notification trigger to refresh active media sessions when music starts
        if (sbn != null && sbn.packageName != packageName) {
            sendBroadcast(Intent("com.example.osos.MEDIA_SESSION_REFRESH").setPackage(packageName))
        }
    }
}
