package com.example.playlistmaker2.presentation

import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker2.Constants
import com.example.playlistmaker2.R
import com.example.playlistmaker2.presentation.util.getParcelableExtraCompat
import com.google.android.material.appbar.MaterialToolbar
import java.util.Locale
import com.example.playlistmaker2.domain.models.Track
import com.example.playlistmaker2.creator.Creator
import com.example.playlistmaker2.domain.api.PlayerInteractor
import com.example.playlistmaker2.domain.models.PlayerState

companion object {
    // Здесь только статические константы, если нужны. playerInteractor сюда НЕ клади.
}

// Внедряем зависимость как поле класса (не статическое!)
private val playerInteractor: PlayerInteractor = Creator.providePlayerInteractor()

private var _track: Track? = null
private val track: Track
    get() = requireNotNull(_track)

private var isPlaying = false
private var isFavorite = false

// ... все lateinit поля для View ...
private lateinit var btnPlay: ImageButton
private lateinit var tvProgressTime: TextView
// ...

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_audio_player)

    _track = intent.getParcelableExtraCompat(Constants.TRACK_EXTRA)
        ?: throw IllegalArgumentException(Constants.ERROR_TRACK_MISSING)

    initViews()
    bindData()
    setupListeners()

    // ВАЖНО: Вызываем логику подготовки плеера здесь, когда View уже созданы
    preparePlayer()
}

private fun preparePlayer() {
    playerInteractor.prepare(
        track,
        object : PlayerInteractor.PlayerConsumer {
            override fun onStateChanged(state: PlayerState) {
                btnPlay.isEnabled = state != PlayerState.DEFAULT
                updatePlayButton(state)
            }

            override fun onProgress(positionMillis: Int) {
                tvProgressTime.text = formatTime(positionMillis)
            }

            override fun onError(message: String?) {
                Log.e(TAG, message ?: "Player error")
                btnPlay.isEnabled = false
            }
        }
    )
}
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_audio_player)

        setupWindowInsets()

        _track = intent.getParcelableExtraCompat(Constants.TRACK_EXTRA)
            ?: throw IllegalArgumentException(Constants.ERROR_TRACK_MISSING)


        initViews()
        bindData()
        setupListeners()
        preparePlayer()

    }
                override fun onPause() {
                    super.onPause()
                    playerInteractor.pause()
                }


        override fun onDestroy() {
            playerInteractor.release()
            super.onDestroy()
        }


    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.root)
        ) { view, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val navigationBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())

            view.updatePadding(
                top = statusBarInsets.top,
                bottom = navigationBarInsets.bottom
            )

            insets
        }
    }
    private fun preparePlayer() {
        val previewUrl = track.previewUrl

        if(previewUrl.isNullOrEmpty()) {
            Log.d(TAG, "Track doesn't contain previewUrl")
            btnPlay.isEnabled = false
            return
        }
        releasePlayer()



        try {

            player.setOnPreparedListener {
                btnPlay.isEnabled = true

                updatePlayButton()
            }

            player.setDataSource(previewUrl)
            player.prepareAsync()

        } catch (e: Exception) {
            Log.e(TAG, "Failed to prepare MediaPlayer", e)

            releasePlayer()
        }
    }






        }
    }
                private fun formatTime(millis: Int): String {
                    val totalSeconds = millis / 1000
                    val minutes = totalSeconds / 60
                    val seconds = totalSeconds % 60
                    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                }
    }


    private fun startPlayer() {

        if (!player.isPlaying) {

            player.start()
        }


  

        if (player.isPlaying) {
            player.pause()
        }
        playerState = STATE_PAUSED
        updatePlayButton()
        handler.removeCallbacks(audioRunnable)
    }
    private fun playbackControl() {
        when(playerState) {

    }
    private fun updatePlayButton() {
        when (playerState) {
            STATE_PLAYING -> {
                btnPlay.setImageResource(R.drawable.ic_pause_100)
            }
            STATE_PREPARED, STATE_PAUSED, STATE_DEFAULT -> {
                btnPlay.setImageResource(R.drawable.ic_play_100)
            }
        }
    }
    private fun releasePlayer() {
        handler.removeCallbacks(audioRunnable)
        val player = mediaPlayer
        if (player != null) {
            try {
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            } catch (e: Exception) {
                Log.e(TAG, "Error releasing MediaPlayer", e)
            }
            mediaPlayer = null
        }

        playerState = STATE_DEFAULT
        btnPlay.isEnabled = false
        btnPlay.setImageResource(R.drawable.ic_play_100)
    }

    private fun initViews() {
        tbAudioPlayer = findViewById(R.id.tbAudioPlayer)
        ivCover = findViewById(R.id.ivCover)
        tvTrackName = findViewById(R.id.tvTrackName)
        tvArtistName = findViewById(R.id.tvArtistName)

        tvDurationLeft = findViewById(R.id.tvDurationLeft)
        tvAlbumLeft = findViewById(R.id.tvAlbumLeft)
        tvYearLeft = findViewById(R.id.tvYearLeft)
        tvGenreLeft = findViewById(R.id.tvGenreLeft)
        tvCountryLeft = findViewById(R.id.tvCountryLeft)

        tvDurationRight = findViewById(R.id.tvDurationRight)
        tvAlbumRight = findViewById(R.id.tvAlbumRight)
        tvYearRight = findViewById(R.id.tvYearRight)
        tvGenreRight = findViewById(R.id.tvGenreRight)
        tvCountryRight = findViewById(R.id.tvCountryRight)

        btnAddToPlaylist = findViewById(R.id.btnAddToPlaylist)
        btnPlay = findViewById(R.id.btnPlay)
        btnFavorite = findViewById(R.id.btnFavorite)
        tvProgressTime = findViewById(R.id.tvProgressTime)
        btnPlay.isEnabled = false

    }

    private fun bindData() {

        val album = track.collectionName
        val year = track.releaseDate?.take(4)

        val trackNameWithAlbum = if (album != null || year != null) {
            val parts = mutableListOf<String>()
            album?.let { parts.add(it) }
            year?.let { parts.add(it) }
            "${track.trackName} (${parts.joinToString(" ")})"
        } else {
            track.trackName
        }
        tvTrackName.text = trackNameWithAlbum
        tvArtistName.text = track.artistName


        tvDurationRight.text = track.trackTime

        if (!track.collectionName.isNullOrEmpty()) {
            tvAlbumRight.text = track.collectionName
            tvAlbumRight.isVisible = true
        } else {
            tvAlbumRight.isVisible = false
        }

        if (!year.isNullOrEmpty()) {
            tvYearRight.text = year
            tvYearRight.isVisible = true
        } else {
            tvYearRight.isVisible = false
        }

        if (!track.primaryGenreName.isNullOrEmpty()) {
            tvGenreRight.text = track.primaryGenreName
            tvGenreRight.isVisible = true
        } else {
            tvGenreRight.isVisible = false
        }

        if (!track.country.isNullOrEmpty()) {
            tvCountryRight.text = track.country
            tvCountryRight.isVisible = true
        } else {
            tvCountryRight.isVisible = false
        }


        tvProgressTime.text = getString(R.string.progress_time_format)
        loadCover()
    }
    private fun loadCover() {

        val cornerRadius = resources.getDimensionPixelSize(R.dimen.spacing_s)
        Glide.with(this)
            .load(track.getCoverArtwork())
            .placeholder(R.drawable.ic_placeholder_45)
            .error(R.drawable.ic_placeholder_45)
            .centerCrop()
            .transform(RoundedCorners(cornerRadius))
            .into(ivCover)
    }

    private fun setupListeners() {
        tbAudioPlayer.setNavigationOnClickListener {
            finish()
        }
        btnPlay.setOnClickListener {
            playbackControl()

        }
        btnFavorite.setOnClickListener {
            Log.d("AudioPlayer", "Favorite clicked")

        }

        btnAddToPlaylist.setOnClickListener {
            Log.d("AudioPlayer", "Add to playlist clicked")

        }

    }
}