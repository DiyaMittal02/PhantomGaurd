package com.phantomguard

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object NotificationHelper {
    const val CHANNEL = "phantomguard_alerts"
    const val SERVICE_ID = 4101

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL, "PhantomGuard alerts", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
    }

    fun serviceNotification(context: Context): Notification {
        createChannel(context)
        return Notification.Builder(context, CHANNEL)
            .setContentTitle("PhantomGuard is protecting your phone")
            .setContentText("Movement monitoring is active")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setOngoing(true)
            .build()
    }

    fun showIncident(context: Context, title: String, detail: String) {
        createChannel(context)
        val manager = context.getSystemService(NotificationManager::class.java)
        val cameraIntent = Intent(context, EvidenceCameraActivity::class.java)
        val cameraPendingIntent = PendingIntent.getActivity(
            context,
            4102,
            cameraIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(context, CHANNEL)
            .setContentTitle("PhantomGuard: $title")
            .setContentText(detail)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_menu_camera, "Open evidence camera", cameraPendingIntent)
            .build()
        manager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    }
}
