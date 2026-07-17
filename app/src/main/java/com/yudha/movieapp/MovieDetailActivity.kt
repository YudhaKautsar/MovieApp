package com.yudha.movieapp

import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import com.bumptech.glide.Glide
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.yudha.movieapp.adapter.ReviewAdapter
import com.yudha.movieapp.base.BaseActivity
import com.yudha.movieapp.data.model.Movie
import com.yudha.movieapp.data.model.ReviewResponse
import com.yudha.movieapp.data.model.VideoResponse
import com.yudha.movieapp.data.repository.MovieRepository
import com.yudha.movieapp.databinding.ActivityMovieDetailBinding
import com.yudha.movieapp.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class MovieDetailActivity : BaseActivity<ActivityMovieDetailBinding>() {

    private val repository = MovieRepository()
    private val reviewAdapter by lazy { ReviewAdapter() }
    
    private val movie by lazy {
        @Suppress("DEPRECATION")
        intent.getParcelableExtra<Movie>(EXTRA_MOVIE)
    }

    override fun inflateBinding(layoutInflater: LayoutInflater): ActivityMovieDetailBinding {
        return ActivityMovieDetailBinding.inflate(layoutInflater)
    }

    override fun setupView() {
        movie?.let {
            setupUI(it)
            fetchTrailer(it.id)
            fetchReviews(it.id)
        } ?: run {
            Toast.makeText(this, "Movie data not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupUI(movie: Movie) {
        setupToolbar(binding.toolbar, movie.title)
        
        binding.tvTitle.text = movie.title
        binding.tvRating.text = String.format(Locale.getDefault(), "%.1f", movie.voteAverage)
        binding.tvDescription.text = movie.overview
        
        val imageUrl = "https://image.tmdb.org/t/p/w500${movie.posterPath}"
        Glide.with(this)
            .load(imageUrl)
            .into(binding.ivPoster)
            
        binding.rvReviews.adapter = reviewAdapter
    }

    private fun fetchTrailer(movieId: Int) {
        repository.getMovieVideos(movieId, Constants.API_KEY).enqueue(object : Callback<VideoResponse> {
            override fun onResponse(call: Call<VideoResponse>, response: Response<VideoResponse>) {
                if (response.isSuccessful) {
                    val videos = response.body()?.results ?: emptyList()
                    val trailer = videos.find { it.site == "YouTube" && it.type == "Trailer" }
                        ?: videos.firstOrNull { it.site == "YouTube" }
                    
                    trailer?.let { setupYoutubePlayer(it.key) }
                        ?: run { binding.youtubePlayerView.visibility = View.GONE }
                }
            }

            override fun onFailure(call: Call<VideoResponse>, t: Throwable) {
                binding.youtubePlayerView.visibility = View.GONE
            }
        })
    }

    private fun setupYoutubePlayer(videoId: String) {
        lifecycle.addObserver(binding.youtubePlayerView)
        binding.youtubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                youTubePlayer.cueVideo(videoId, 0f)
            }
        })
    }

    private fun fetchReviews(movieId: Int) {
        binding.pbReviews.visibility = View.VISIBLE
        repository.getMovieReviews(movieId, Constants.API_KEY).enqueue(object : Callback<ReviewResponse> {
            override fun onResponse(call: Call<ReviewResponse>, response: Response<ReviewResponse>) {
                binding.pbReviews.visibility = View.GONE
                if (response.isSuccessful) {
                    val reviews = response.body()?.results ?: emptyList()
                    if (reviews.isEmpty()) {
                        binding.tvNoReviews.visibility = View.VISIBLE
                    } else {
                        reviewAdapter.setData(reviews)
                    }
                }
            }

            override fun onFailure(call: Call<ReviewResponse>, t: Throwable) {
                binding.pbReviews.visibility = View.GONE
                binding.tvNoReviews.visibility = View.VISIBLE
                binding.tvNoReviews.text = "Failed to load reviews"
            }
        })
    }

    companion object {
        const val EXTRA_MOVIE = "extra_movie"
    }
}
