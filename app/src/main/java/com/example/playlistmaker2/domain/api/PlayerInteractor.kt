package com.example.playlistmaker2.domain.api

import com.example.playlistmaker2.domain.models.PlayerState
import com.example.playlistmaker2.domain.models.Track

interface PlayerInteractor {
    fun prepare(track: Track, consumer: PlayerConsumer)
    fun playPause()
    fun pause()
    fun release()
    interface PlayerConsumer {
        fun onStateChanged(state: PlayerState)
        fun onProgress(positionMillis: Int)
        fun onError(message: String?)
    }
}