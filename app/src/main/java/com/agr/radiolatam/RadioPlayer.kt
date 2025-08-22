package com.agr.radiolatam


import android.content.Context
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

object RadioPlayer {
    private var exoPlayer: ExoPlayer? = null

    fun play(context: Context, url: String) {
        stop()
        exoPlayer = ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            play()
        }
        Log.d("ExoPlayer", "Reproduciendo: $url")
    }

    fun stop() {
        exoPlayer?.stop()
        exoPlayer?.release()
        exoPlayer = null
        Log.d("ExoPlayer", "Reproductor detenido")
    }

    fun isPlaying(): Boolean = exoPlayer?.isPlaying == true
}