package com.offplay.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.offplay.R
import com.offplay.presentation.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class DownloadForegroundService : android.app.Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    
    companion object {
        const val NOTIFICATION_ID = 1001
        const val ACTION_DOWNLOAD = "com.offplay.action.DOWNLOAD"
        const val EXTRA_URL = "extra_url"
        const val EXTRA_TITLE = "extra_title"
    }

    override fun onCreate() {
        super.onCreate()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_DOWNLOAD -> {
                val url = intent.getStringExtra(EXTRA_URL)
                val title = intent.getStringExtra(EXTRA_TITLE)
                startDownload(url, title)
            }
        }
        return START_STICKY
    }

    private fun startDownload(url: String?, title: String?) {
        val notification = createNotification(title ?: "Descargando...")
        startForeground(NOTIFICATION_ID, notification)

        serviceScope.launch(Dispatchers.IO) {
            // Download logic will be implemented in domain layer
            // This is just a placeholder for the foreground service structure
        }
    }

    private fun createNotification(title: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, OffPlayApp.DOWNLOAD_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText("Preparando descarga...")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setProgress(100, 0, true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
