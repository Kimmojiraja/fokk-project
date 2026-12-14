package com.adshield.app.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.media.session.MediaSession
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import com.adshield.app.AdShieldApp
import com.adshield.app.R
import com.adshield.app.ui.MediaHubActivity

/**
 * Foreground service for continuous, uninterrupted audio and video playback.
 * Running as a ForegroundService with FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
 * and native MediaStyle notification powers system media controls:
 * - Quick Settings rich media player carousel (with album art and scrubber)
 * - Dynamic Island / Status capsule on Android / OxygenOS / HyperOS
 * - Lockscreen media playback controls
 */
class FokkMediaPlaybackService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null

    companion object {
        const val NOTIFICATION_ID = 4004
        const val ACTION_START = "com.adshield.app.action.START_MEDIA_FOREGROUND"
        const val ACTION_STOP = "com.adshield.app.action.STOP_MEDIA_FOREGROUND"
        const val ACTION_TOGGLE = "com.adshield.app.action.MEDIA_TOGGLE"
        const val ACTION_REWIND_10 = "com.adshield.app.action.MEDIA_REWIND_10"
        const val ACTION_FORWARD_10 = "com.adshield.app.action.MEDIA_FORWARD_10"
        const val ACTION_NEXT = "com.adshield.app.action.MEDIA_NEXT"
        const val ACTION_PREV = "com.adshield.app.action.MEDIA_PREV"
        const val EXTRA_TITLE = "extra_media_title"
        const val EXTRA_HOST = "extra_media_host"
        const val EXTRA_IS_PLAYING = "extra_is_playing"

        @Volatile
        var activeSessionToken: MediaSession.Token? = null

        @Volatile
        var activeArtBitmap: Bitmap? = null

        @Volatile
        var mediaControlHandler: ((String) -> Unit)? = null

        fun start(context: Context, title: String, host: String, isPlaying: Boolean) {
            val intent = Intent(context, FokkMediaPlaybackService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_HOST, host)
                putExtra(EXTRA_IS_PLAYING, isPlaying)
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {}
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, FokkMediaPlaybackService::class.java))
            } catch (e: Exception) {}
        }
    }

    override fun onCreate() {
        super.onCreate()
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "FokkShield:ForegroundMediaWakeLock")
        wakeLock?.setReferenceCounted(false)
        try {
            wakeLock?.acquire(2 * 60 * 60 * 1000L)
        } catch (e: Exception) {}
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP) {
            releaseAndStop()
            return START_NOT_STICKY
        }
        if (action == ACTION_TOGGLE || action == ACTION_REWIND_10 || action == ACTION_FORWARD_10 || action == ACTION_NEXT || action == ACTION_PREV) {
            Handler(Looper.getMainLooper()).post {
                mediaControlHandler?.invoke(action)
            }
            return START_STICKY
        }

        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Media Playing"
        val host = intent?.getStringExtra(EXTRA_HOST) ?: "Fokk Shield"
        val isPlaying = intent?.getBooleanExtra(EXTRA_IS_PLAYING, true) ?: true

        if (!isPlaying) {
            try {
                if (wakeLock?.isHeld == true) wakeLock?.release()
            } catch (e: Exception) {}
        } else {
            try {
                wakeLock?.acquire(2 * 60 * 60 * 1000L)
            } catch (e: Exception) {}
        }

        val notification = buildMediaNotification(title, host, isPlaying)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.notify(NOTIFICATION_ID, notification)
        }

        return START_STICKY
    }

    private fun buildMediaNotification(title: String, host: String, isPlaying: Boolean): Notification {
        val playIntent = Intent(this, FokkMediaPlaybackService::class.java).apply {
            action = ACTION_TOGGLE
        }
        val rewIntent = Intent(this, FokkMediaPlaybackService::class.java).apply {
            action = ACTION_REWIND_10
        }
        val fwdIntent = Intent(this, FokkMediaPlaybackService::class.java).apply {
            action = ACTION_FORWARD_10
        }
        val contentIntent = Intent(this, MediaHubActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val stopIntent = Intent(this, FokkMediaPlaybackService::class.java).apply {
            action = ACTION_STOP
        }
        val pFlags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        val pPlay = PendingIntent.getService(this, 101, playIntent, pFlags)
        val pRew = PendingIntent.getService(this, 102, rewIntent, pFlags)
        val pFwd = PendingIntent.getService(this, 103, fwdIntent, pFlags)
        val pContent = PendingIntent.getActivity(this, 100, contentIntent, pFlags)
        val pStop = PendingIntent.getService(this, 104, stopIntent, pFlags)

        val token = activeSessionToken
        val art = activeArtBitmap

        val builder = Notification.Builder(this, AdShieldApp.CHANNEL_ID_MEDIA_PLAYBACK)
            .setSmallIcon(if (isPlaying) R.drawable.ic_media_play else R.drawable.ic_media_pause)
            .setContentTitle(if (title.isNotBlank()) title else "Media Playing")
            .setContentText(host)
            .setContentIntent(pContent)
            .setDeleteIntent(pStop)
            .setOngoing(isPlaying)
            .setVisibility(Notification.VISIBILITY_PUBLIC)

        if (art != null) {
            builder.setLargeIcon(art)
        }

        val actRew = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_media_rewind_10),
            "-10s",
            pRew
        ).build()

        val actPlayPause = Notification.Action.Builder(
            Icon.createWithResource(
                this,
                if (isPlaying) R.drawable.ic_media_pause else R.drawable.ic_media_play
            ),
            if (isPlaying) "Pause" else "Play",
            pPlay
        ).build()

        val actFwd = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_media_forward_10),
            "+10s",
            pFwd
        ).build()

        builder.addAction(actRew)
        builder.addAction(actPlayPause)
        builder.addAction(actFwd)

        if (token != null) {
            val mediaStyle = Notification.MediaStyle()
                .setMediaSession(token)
                .setShowActionsInCompactView(0, 1, 2)
            builder.setStyle(mediaStyle)
        }

        return builder.build()
    }

    private fun releaseAndStop() {
        activeArtBitmap = null
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (e: Exception) {}
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Removing Fokk from Recents is an explicit close: do not leave its
        // playback notification or wake lock running after the task is gone.
        releaseAndStop()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        releaseAndStop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
