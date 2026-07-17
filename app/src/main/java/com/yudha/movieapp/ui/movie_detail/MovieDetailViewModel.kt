package com.yudha.movieapp.ui.movie_detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yudha.movieapp.data.model.Review
import com.yudha.movieapp.data.model.Video
import com.yudha.movieapp.data.repository.MovieRepository
import com.yudha.movieapp.utils.Constants
import kotlinx.coroutines.launch
import javax.inject.Inject

class MovieDetailViewModel @Inject constructor(private val repository: MovieRepository) : ViewModel() {

    private val _trailer = MutableLiveData<Video?>()
    val trailer: LiveData<Video?> get() = _trailer

    private val _reviews = MutableLiveData<List<Review>>()
    val reviews: LiveData<List<Review>> get() = _reviews

    private val _isLoadingReviews = MutableLiveData<Boolean>()
    val isLoadingReviews: LiveData<Boolean> get() = _isLoadingReviews

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    fun fetchTrailer(movieId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getMovieVideos(movieId, Constants.API_KEY)
                val videos = response.results
                val trailer = videos.find { it.site.equals("YouTube", true) && it.type.equals("Trailer", true) }
                    ?: videos.firstOrNull { it.site.equals("YouTube", true) }
                _trailer.value = trailer
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            }
        }
    }

    fun fetchReviews(movieId: Int) {
        _isLoadingReviews.value = true
        viewModelScope.launch {
            try {
                val response = repository.getMovieReviews(movieId, Constants.API_KEY)
                _reviews.value = response.results
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load reviews"
            } finally {
                _isLoadingReviews.value = false
            }
        }
    }
}
