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
import com.example.playlistmaker2.creator.Creator
import com.example.playlistmaker2.domain.api.PlayerInteractor
import com.example.playlistmaker2.domain.models.PlayerState
import com.example.playlistmaker2.domain.models.Track
import com.example.playlistmaker2.presentation.util.getParcelableExtraCompat
import com.google.android.material.appbar.MaterialToolbar
import java.util.Locale

class AudioPlayerActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "AudioPlayer"
    }

    private val playerInteractor = Creator.providePlayerInteractor()

    private var _track: Track? = null
    private val track: Track
        get() = requireNotNull(_track)

    private lateinit var tbAudioPlayer: MaterialToolbar
    private lateinit var ivCover: ImageView
    private lateinit var tvTrackName: TextView
    private lateinit var tvArtistName: TextView

    private lateinit var tvDurationLeft: TextView
    private lateinit var tvAlbumLeft: TextView
    private lateinit var tvYearLeft: TextView
    private lateinit var tvGenreLeft: TextView
    private lateinit var tvCountryLeft: TextView

    private lateinit var tvDurationRight: TextView
    private lateinit var tvAlbumRight: TextView
    private lateinit var tvYearRight: TextView
    private lateinit var tvGenreRight: TextView
    private lateinit var tvCountryRight: TextView

    private lateinit var btnAddToPlaylist: ImageButton
    private lateinit var btnPlay: ImageButton
    private lateinit var btnFavorite: ImageButton

    private lateinit var tvProgressTime: TextView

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

    private fun formatTime(millis: Int): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    private fun playbackControl() {
        playerInteractor.playPause()
    }

    private fun updatePlayButton(state: PlayerState) {
        if (state == PlayerState.PLAYING) {
            btnPlay.setImageResource(R.drawable.ic_pause_100)
        } else {
            btnPlay.setImageResource(R.drawable.ic_play_100)
        }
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
            Log.d(TAG, "Favorite clicked")
        }
        btnAddToPlaylist.setOnClickListener {
            Log.d(TAG, "Add to playlist clicked")
        }
    }
}