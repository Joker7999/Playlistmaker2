package com.example.playlistmaker2.domain.impl

import com.example.playlistmaker2.domain.api.PlayerInteractor
import com.example.playlistmaker2.domain.api.PlayerRepository
import com.example.playlistmaker2.domain.models.PlayerState
import com.example.playlistmaker2.domain.models.Track

class PlayerInteractorImpl(
    private val repository: PlayerRepository
) : PlayerInteractor {
    private var state = PlayerState.DEFAULT
    private var consumer: PlayerInteractor.PlayerConsumer? = null

    private val repositoryListener = object : PlayerRepository.PlayerListener {
        override fun onPrepared() {
            state = PlayerState.PREPARED
            consumer?.onStateChanged(state)
        }

        override fun onCompletion() {
            state = PlayerState.PREPARED
            consumer?.onProgress(0)
            consumer?.onStateChanged(state)
        }

        override fun onError(message: String?) {
            state = PlayerState.DEFAULT
            consumer?.onStateChanged(state)
            consumer?.onError(message)
        }

        override fun onProgress(positionMillis: Int) {
            consumer?.onProgress(positionMillis)
        }
    }

    override fun prepare(track: Track, consumer: PlayerInteractor.PlayerConsumer) {
        this.consumer = consumer
        state = PlayerState.DEFAULT
        consumer.onStateChanged(state)

        val previewUrl = track.previewUrl
        if (previewUrl.isNullOrEmpty()) {
            consumer.onError("Track doesn't contain previewUrl")
            return
        }

        repository.prepare(previewUrl, repositoryListener)
    }

    override fun playPause() {
        when (state) {
            PlayerState.PREPARED, PlayerState.PAUSED -> {
                repository.play()
                state = PlayerState.PLAYING
                consumer?.onStateChanged(state)
            }

            PlayerState.PLAYING -> {
                repository.pause()
                state = PlayerState.PAUSED
                consumer?.onStateChanged(state)
            }

            PlayerState.DEFAULT -> Unit
        }
    }

    override fun pause() {
        if (state == PlayerState.PLAYING) {
            repository.pause()
            state = PlayerState.PAUSED
            consumer?.onStateChanged(state)
        }
    }

    override fun release() {
        repository.release()
        state = PlayerState.DEFAULT
        consumer = null
    }
}