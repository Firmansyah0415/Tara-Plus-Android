package com.tara.tara.ui.education

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.tara.tara.R
import android.content.pm.ActivityInfo
import android.os.Build
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.activity.OnBackPressedCallback
import androidx.core.text.HtmlCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.FullscreenListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import com.tara.tara.data.model.Education
import com.tara.tara.databinding.ActivityEducationDetailBinding
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.education.EducationDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.ZoneId

@AndroidEntryPoint
class EducationDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEducationDetailBinding
    private val viewModel: EducationDetailViewModel by viewModels()

    private var educationSlug: String? = null
    private lateinit var youtubePlayerView: YouTubePlayerView

    private var isFullscreen = false
    private var exitFullscreen: (() -> Unit)? = null

    private var isPlayerInitialized = false

    companion object {
        const val EXTRA_EDUCATION_SLUG = "EXTRA_EDUCATION_SLUG"
        private const val TAG = "EducationDetailActivity"
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEducationDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdge()
        youtubePlayerView = binding.youtubePlayerView
        educationSlug = intent.getStringExtra(EXTRA_EDUCATION_SLUG)
        setupUI()
        observeViewModel()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isFullscreen) {
                    this@EducationDetailActivity.exitFullscreen?.invoke()
                } else {
                    finish()
                }
            }
        })

        educationSlug?.let { slug ->
            viewModel.getEducationDetail(slug)
        } ?: run {
            Toast.makeText(this, "Data edukasi tidak valid", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = ContextCompat.getColor(this, R.color.primary)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.setPadding(view.paddingLeft, statusBarInsets.top, view.paddingRight, view.paddingBottom)
            insets
        }
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.swipeRefresh.setOnRefreshListener {
            // Saat refresh, panggil lagi viewmodel
            educationSlug?.let { slug ->
                viewModel.getEducationDetail(slug)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun observeViewModel() {
        viewModel.educationDetail.observe(this) { result ->
            binding.swipeRefresh.isRefreshing = false

            when (result) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.nestedScrollView.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.nestedScrollView.visibility = View.VISIBLE

                    val education = result.data
                    if (education != null) {
                        displayEducationDetail(education)
                    } else {
                        Toast.makeText(this, "Data edukasi tidak ditemukan", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.nestedScrollView.visibility = View.GONE
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun formatDateToMakassar(dateString: String): String {
        return try {
            val utcDateTime = ZonedDateTime.parse(dateString)
            val makassarZone = ZoneId.of("Asia/Makassar")
            val localDateTime = utcDateTime.withZoneSameInstant(makassarZone)
            val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm:ss")
            localDateTime.format(formatter)
        } catch (e: Exception) {
            dateString
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun displayEducationDetail(education: Education) {
        binding.apply {
            toolbar.title = education.categoryName ?: "Edukasi"
            tvTitle.text = education.title

            if (!education.description.isNullOrEmpty()) {
                tvDescription.text = HtmlCompat.fromHtml(education.description, HtmlCompat.FROM_HTML_MODE_LEGACY)
                tvDescription.visibility = View.VISIBLE
            } else {
                tvDescription.visibility = View.GONE
            }
            education.publishedAt?.let { date ->
                tvPublishedDate.text = "Dipublikasikan: ${formatDateToMakassar(date)}"
                tvPublishedDate.visibility = View.VISIBLE
            }

            initYouTubePlayer(education.youtubeUrl)
        }
    }

    private fun initYouTubePlayer(youtubeUrl: String?) {
        val videoId = extractYoutubeId(youtubeUrl ?: "")
        if (videoId.isNullOrEmpty()) {
            youtubePlayerView.visibility = View.GONE
            Toast.makeText(this, "Video tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        // --- INI PERUBAHANNYA ---
        // Ganti lambda sederhana dengan object callback
        if (isPlayerInitialized) {
            youtubePlayerView.getYouTubePlayerWhenReady(object : YouTubePlayerCallback {
                override fun onYouTubePlayer(youTubePlayer: YouTubePlayer) {
                    youTubePlayer.cueVideo(videoId, 0f)
                }
            })
            return
        }
        // --- AKHIR PERUBAHAN ---

        youtubePlayerView.visibility = View.VISIBLE
        lifecycle.addObserver(youtubePlayerView)

        youtubePlayerView.enableAutomaticInitialization = false

        youtubePlayerView.addFullscreenListener(object : FullscreenListener {
            override fun onEnterFullscreen(fullscreenView: View, exitFullscreen: () -> Unit) {
                isFullscreen = true
                this@EducationDetailActivity.exitFullscreen = exitFullscreen

                binding.fullscreenViewContainer.visibility = View.VISIBLE
                binding.fullscreenViewContainer.addView(fullscreenView)
                binding.mainContent.visibility = View.GONE

                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
            }

            override fun onExitFullscreen() {
                isFullscreen = false
                this@EducationDetailActivity.exitFullscreen = null

                binding.fullscreenViewContainer.visibility = View.GONE
                binding.fullscreenViewContainer.removeAllViews()
                binding.mainContent.visibility = View.VISIBLE

                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        })

        val listener = object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                Log.d(TAG, "[YouTube] Player ready. Loading: $videoId")
                youTubePlayer.cueVideo(videoId, 0f)
            }

            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                Log.e(TAG, "[YouTube] Player error: ${error.name}")
                // Error "No value passed for parameter 'context'" seharusnya hilang
                // setelah error di atas diperbaiki.
                Toast.makeText(
                    this@EducationDetailActivity,
                    "Terjadi kesalahan pemutaran video: ${error.name}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val options = IFramePlayerOptions.Builder(this)
            .controls(1)
            .fullscreen(1)
            .build()

        youtubePlayerView.initialize(listener, options)

        isPlayerInitialized = true
    }

    private fun extractYoutubeId(url: String): String? {
        return try {
            val cleanUrl = url.trim()
                .replace("m.youtube.com", "youtube.com")
                .replace("www.youtube.com", "youtube.com")

            val videoId = when {
                cleanUrl.contains("youtu.be/") -> {
                    cleanUrl.substringAfter("youtu.be/").substringBefore("?").substringBefore("&")
                }
                cleanUrl.contains("watch?v=") -> {
                    cleanUrl.substringAfter("watch?v=").substringBefore("&").substringBefore("?")
                }
                cleanUrl.contains("/embed/") -> {
                    cleanUrl.substringAfter("/embed/").substringBefore("?").substringBefore("&")
                }
                cleanUrl.contains("/v/") -> {
                    cleanUrl.substringAfter("/v/").substringBefore("?").substringBefore("&")
                }
                else -> null
            }

            Log.d(TAG, "[YouTube] Extracted ID: $videoId from URL: $url")
            videoId
        } catch (e: Exception) {
            Log.e(TAG, "[YouTube] Error extracting ID: ${e.message}")
            null
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        if (::youtubePlayerView.isInitialized) {
            youtubePlayerView.release()
        }
    }
}