package com.example.playlistmaker2.data.repository

import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import com.example.playlistmaker2.domain.api.PlayerRepository

class PlayerRepositoryImpl : PlayerRepository {
    private val handler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    private var listener: PlayerRepository.PlayerListener? = null
    private var progressRunnable: Runnable? = null

    override fun prepare(url: String, listener: PlayerRepository.PlayerListener) {
        release()
        this.listener = listener

        val player = MediaPlayer()
        mediaPlayer = player

        try {
            player.setOnPreparedListener {
                listener.onPrepared()
            }

            player.setOnCompletionListener {
                stopProgress()
                listener.onProgress(0)
                listener.onCompletion()
            }

            player.setOnErrorListener { _, what, extra ->
                stopProgress()
                listener.onError("MediaPlayer error: what=$what, extra=$extra")
                true
            }

            player.setDataSource(url)
            player.prepareAsync()
        } catch (e: Exception) {
            listener.onError(e.message)
            release()
        }
    }

    override fun play() {
        val player = mediaPlayer ?: return
        if (!player.isPlaying) {
            player.start()
        }
        startProgress()
    }

    override fun pause() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        }
        stopProgress()
    }

    override fun release() {
        stopProgress()
        val player = mediaPlayer
        if (player != null) {
            try {
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            } catch (_: Exception) {
            }
            mediaPlayer = null
        }
        listener = null
    }

    private fun startProgress() {
        stopProgress()
        val runnable = object : Runnable {
            override fun run() {
                val player = mediaPlayer ?: return
                if (player.isPlaying) {
                    listener?.onProgress(player.currentPosition)
                    handler.postDelayed(this, UPDATE_INTERVAL)
                }
            }
        }
        progressRunnable = runnable
        handler.post(runnable)
    }

    private fun stopProgress() {
        progressRunnable?.let { handler.removeCallbacks(it) }
        progressRunnable = null
    }

    private companion object {
        const val UPDATE_INTERVAL = 300L
    }
}