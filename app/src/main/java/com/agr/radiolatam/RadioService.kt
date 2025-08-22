package com.agr.radiolatam

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class RadioService : Service() {

    private var exoPlayer: ExoPlayer? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Servicio creado")
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val url = intent?.getStringExtra(EXTRA_URL)

        if (url == null) {
            Log.e(TAG, "No se recibió URL, deteniendo servicio")
            stopSelf()
            return START_NOT_STICKY
        }

        Log.d(TAG, "Iniciando reproducción de URL: $url")

        if (exoPlayer == null) {
            Log.d(TAG, "Creando instancia de ExoPlayer")
            exoPlayer = ExoPlayer.Builder(this).build()

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .setUsage(C.USAGE_MEDIA)
                .build()

            exoPlayer?.setAudioAttributes(audioAttributes, true)
        } else {
            Log.d(TAG, "ExoPlayer ya existente. Reiniciando reproducción")
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
        }

        val mediaItem = MediaItem.fromUri(url)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.prepare()
        exoPlayer?.play()

        Log.d(TAG, "Reproducción iniciada")

        // Iniciar foreground con notificación visible
        startForeground(NOTIFICATION_ID, createNotification())

        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        Log.d(TAG, "Aplicación cerrada desde multitarea, deteniendo servicio")
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Servicio destruido. Releasing ExoPlayer.")
        exoPlayer?.release()
        exoPlayer = null
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Radio Sync")
            .setContentText("Reproduciendo estación en vivo")
            .setSmallIcon(android.R.drawable.ic_media_play) // usa temporalmente un ícono del sistema
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Radio Playback",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para reproducción de radio en segundo plano"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val EXTRA_URL = "extra_url"
        const val CHANNEL_ID = "radio_playback_channel"
        const val NOTIFICATION_ID = 1001
        const val TAG = "RadioService"

        fun start(context: Context, url: String) {
            Log.d(TAG, "Enviando intent para iniciar servicio con URL: $url")
            val intent = Intent(context, RadioService::class.java).apply {
                putExtra(EXTRA_URL, url)
            }
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            Log.d(TAG, "Deteniendo servicio de radio")
            context.stopService(Intent(context, RadioService::class.java))
        }
    }
}