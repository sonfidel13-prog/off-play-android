package com.offplay

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.github.yausername.youtubedl_android.YoutubeDL
import com.github.yausername.youtubedl_android.YoutubeDLRequest
import com.offplay.data.remote.newpipe.NewPipeSearchEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlin.coroutines.CoroutineContext

class OffPlayApp : Application() {

    val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Initialize NewPipeExtractor para búsquedas sin API Key
        NewPipeSearchEngine.initialize()
        
        // Initialize YouTubeDL-Android para descargas
        initYoutubeDL()
        
        // Create notification channels
        createNotificationChannels()
    }

    private fun initYoutubeDL() {
        try {
            val ffmpegRequest = YoutubeDLRequest().apply {
                addOption("-i")
            }
            YoutubeDL.getInstance().init(this, ffmpegRequest)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Playback channel
            val playbackChannel = NotificationChannel(
                PLAYBACK_CHANNEL_ID,
                "Reproducción de música",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controles de reproducción"
                setShowBadge(false)
            }

            // Download channel
            val downloadChannel = NotificationChannel(
                DOWNLOAD_CHANNEL_ID,
                "Descargas",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Progreso de descargas"
                setShowBadge(false)
            }

            notificationManager.createNotificationChannels(listOf(playbackChannel, downloadChannel))
        }
    }

    companion object {
        const val PLAYBACK_CHANNEL_ID = "playback_channel"
        const val DOWNLOAD_CHANNEL_ID = "download_channel"
        
        lateinit var instance: OffPlayApp
            private set
    }
}
