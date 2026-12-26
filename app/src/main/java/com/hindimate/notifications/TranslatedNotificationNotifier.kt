package com.hindimate.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.hindimate.R
import com.hindimate.app.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Posts silent, auto-cancel Hindi translation notifications in the notification shade
 * when enabled and permitted (Android does not allow editing another app's notification directly).
 */
@Singleton
class TranslatedNotificationNotifier @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    private val notificationIdCounter = AtomicInteger(1000)

    fun showTranslatedNotification(
        appName: String,
        senderTitle: String?,
        originalSnippet: String,
        translatedText: String,
        notificationKey: String? = null
    ) {
        if (!hasPostPermission()) return
        ensureChannelExists()

        val id = if (!notificationKey.isNullOrBlank()) {
            2000 + (notificationKey.hashCode() and 0x7FFF)
        } else {
            notificationIdCounter.incrementAndGet()
        }
        val title = buildString {
            append(appName)
            if (!senderTitle.isNullOrBlank()) {
                append(" • ")
                append(senderTitle)
            }
            append(" (Hindi)")
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_NOTIFICATIONS, true)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            id,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val copyIntent = Intent(context, CopyTranslationReceiver::class.java).apply {
            putExtra(CopyTranslationReceiver.EXTRA_TRANSLATED_TEXT, translatedText)
        }
        val copyPendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            copyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_translate)
            .setContentTitle(title)
            .setContentText(translatedText)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$translatedText\n\nOriginal: $originalSnippet")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(0, "Copy Hindi", copyPendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently by user
        }
    }

    fun cancelAll() {
        runCatching {
            NotificationManagerCompat.from(context).cancelAll()
        }
    }

    fun hasPostPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun ensureChannelExists() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Translated Message Previews",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Silent Hindi translations of incoming messaging notifications"
            setSound(null, null)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "hindimate_translated_messages"
        const val EXTRA_OPEN_NOTIFICATIONS = "extra_open_notifications"
    }
}
