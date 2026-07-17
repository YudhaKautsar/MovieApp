package com.yudha.movieapp.ui.movie_detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yudha.movieapp.data.model.Review
import com.yudha.movieapp.data.model.ReviewResponse
import com.yudha.movieapp.data.model.Video
import com.yudha.movieapp.data.model.VideoResponse
import com.yudha.movieapp.data.repository.MovieRepository
import com.yudha.movieapp.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MovieDetailViewModel : ViewModel() {
    private val repository = MovieRepository()

    private val _trailer = MutableLiveData<Video?>()
    val trailer: LiveData<Video?> get() = _trailer

    private val _reviews = MutableLiveData<List<Review>>()
    val reviews: LiveData<List<Review>> get() = _reviews

    private val _isLoadingReviews = MutableLiveData<Boolean>()
    val isLoadingReviews: LiveData<Boolean> get() = _isLoadingReviews

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    fun fetchTrailer(movieId: Int) {
        repository.getMovieVideos(movieId, Constants.API_KEY).enqueue(object : Callback<VideoResponse> {
            override fun onResponse(call: Call<VideoResponse>, response: Response<VideoResponse>) {
                if (response.isSuccessful) {
                    val videos = response.body()?.results ?: emptyList()
                    val trailer = videos.find { it.site.equals("YouTube", true) && it.type.equals("Trailer", true) }
                        ?: videos.firstOrNull { it.site.equals("YouTube", true) }
                    _trailer.value = trailer
                }
            }

            override fun onFailure(call: Call<VideoResponse>, t: Throwable) {
                _error.value = t.message ?: "Unknown error"
            }
        })
    }

    fun fetchReviews(movieId: Int) {
        _isLoadingReviews.value = true
        repository.getMovieReviews(movieId, Constants.API_KEY).enqueue(object : Callback<ReviewResponse> {
            override fun onResponse(call: Call<ReviewResponse>, response: Response<ReviewResponse>) {
                _isLoadingReviews.value = false
                if (response.isSuccessful) {
                    _reviews.value = response.body()?.results ?: emptyList()
                } else {
                    _error.value = "Failed to load reviews"
                }
            }

            override fun onFailure(call: Call<ReviewResponse>, t: Throwable) {
                _isLoadingReviews.value = false
                _error.value = t.message ?: "Unknown error"
            }
        })
    }
}
