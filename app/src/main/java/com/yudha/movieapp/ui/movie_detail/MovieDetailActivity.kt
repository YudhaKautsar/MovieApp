package com.yudha.movieapp.ui.movie_detail

import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.yudha.movieapp.MovieApplication
import com.yudha.movieapp.R
import com.yudha.movieapp.base.BaseActivity
import com.yudha.movieapp.data.model.Movie
import com.yudha.movieapp.databinding.ActivityMovieDetailBinding
import java.util.Locale
import javax.inject.Inject

class MovieDetailActivity : BaseActivity<ActivityMovieDetailBinding>() {

    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory

    private val viewModel: MovieDetailViewModel by viewModels { viewModelFactory }
    private val reviewAdapter by lazy { ReviewAdapter() }

    private val movie by lazy {
        @Suppress("DEPRECATION")
        intent.getParcelableExtra<Movie>(EXTRA_MOVIE)
    }

    override fun inflateBinding(layoutInflater: LayoutInflater): ActivityMovieDetailBinding {
        return ActivityMovieDetailBinding.inflate(layoutInflater)
    }

    override fun setupView() {
        (application as MovieApplication).appComponent.inject(this)

        setupToolbar()
        setupYoutubePlayer()
        setupRecyclerView()
        
        movie?.let {
            displayMovieDetails(it)
            observeViewModel(it.id)
        } ?: run {
            Toast.makeText(this, "Movie data not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupRecyclerView() {
        binding.rvReviews.adapter = reviewAdapter
    }

    private fun displayMovieDetails(movie: Movie) {
        binding.tvTitle.text = movie.title
        binding.tvRating.text = String.format(Locale.getDefault(), "%.1f", movie.voteAverage)
        binding.tvDescription.text = movie.overview
        binding.tvReleaseDate.text = movie.releaseDate ?: "N/A"

        val posterUrl = "https://image.tmdb.org/t/p/w500${movie.posterPath}"
        val backdropUrl = "https://image.tmdb.org/t/p/w780${movie.backdropPath ?: movie.posterPath}"

        Glide.with(this)
            .load(posterUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .into(binding.ivPoster)

        Glide.with(this)
            .load(backdropUrl)
            .centerCrop()
            .into(binding.ivBackdrop)
    }

    private fun observeViewModel(movieId: Int) {
        viewModel.fetchTrailer(movieId)
        viewModel.fetchReviews(movieId)

        viewModel.trailer.observe(this) { trailer ->
            if (trailer != null) {
                binding.youtubePlayerView.visibility = View.VISIBLE
                loadVideo(trailer.key)
            } else {
                binding.youtubePlayerView.visibility = View.GONE
            }
        }

        viewModel.reviews.observe(this) { reviews ->
            if (reviews.isEmpty()) {
                binding.tvNoReviews.visibility = View.VISIBLE
                binding.rvReviews.visibility = View.GONE
            } else {
                binding.tvNoReviews.visibility = View.GONE
                binding.rvReviews.visibility = View.VISIBLE
                reviewAdapter.setData(reviews)
            }
        }

        viewModel.isLoadingReviews.observe(this) { isLoading ->
            binding.pbReviews.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { errorMessage ->
            if (errorMessage.isNotEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupYoutubePlayer() {
        binding.youtubePlayerView.enableAutomaticInitialization = false
        lifecycle.addObserver(binding.youtubePlayerView)
    }

    private fun loadVideo(videoId: String) {
        val iFramePlayerOptions = IFramePlayerOptions.Builder()
            .controls(1)
            .fullscreen(1)
            .build()

        binding.youtubePlayerView.initialize(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                youTubePlayer.cueVideo(videoId, 0f)
            }
        }, iFramePlayerOptions)
    }

    companion object {
        const val EXTRA_MOVIE = "extra_movie"
    }
}
