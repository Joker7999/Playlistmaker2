package com.example.playlistmaker2.domain.api

interface PlayerRepository {
    fun prepare(url: String, listener: PlayerListener)
    fun play()
    fun pause()
    fun release()
    interface PlayerListener {
        fun onPrepared()
        fun onCompletion()
        fun onError(message: String?)
        fun onProgress(positionMillis: Int)
    }
}