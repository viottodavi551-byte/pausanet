package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
    const val CHANNEL_ID = "pausanet_control_channel"
    const val NOTIFICATION_ID = 1042

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun buildServiceNotification(
        context: Context,
        isPaused: Boolean,
        remainingSeconds: Int,
        appSummary: String,
        showActions: Boolean
    ): Notification {
        ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isPaused) {
            if (remainingSeconds > 0) "Conexão pausada • ${remainingSeconds}s"
            else context.getString(R.string.notif_title_paused)
        } else {
            context.getString(R.string.notif_title_active)
        }

        val text = if (isPaused) {
            "Bloqueando rede de: $appSummary"
        } else {
            "Monitorando: $appSummary (toque para controlar)"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_pausanet)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(contentPending)

        if (showActions) {
            val toggleIntent = Intent(context, OverlayControllerService::class.java).apply {
                action = OverlayControllerService.ACTION_TOGGLE_PAUSE
                putExtra(OverlayControllerService.EXTRA_SOURCE, "Notificação")
            }
            val togglePending = PendingIntent.getService(
                context,
                101,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val toggleLabel = if (isPaused) {
                context.getString(R.string.action_resume)
            } else {
                context.getString(R.string.action_pause)
            }
            builder.addAction(
                if (isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause,
                toggleLabel,
                togglePending
            )

            val stopIntent = Intent(context, OverlayControllerService::class.java).apply {
                action = OverlayControllerService.ACTION_STOP
            }
            val stopPending = PendingIntent.getService(
                context,
                102,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Parar",
                stopPending
            )
        }

        return builder.build()
    }

    fun updateNotification(
        context: Context,
        isPaused: Boolean,
        remainingSeconds: Int,
        appSummary: String,
        showActions: Boolean
    ) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        runCatching {
            manager.notify(
                NOTIFICATION_ID,
                buildServiceNotification(context, isPaused, remainingSeconds, appSummary, showActions)
            )
        }
    }
}
