package com.yudha.movieapp.ui.movie_list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yudha.movieapp.data.model.Movie
import com.yudha.movieapp.data.repository.MovieRepository
import com.yudha.movieapp.utils.Constants
import kotlinx.coroutines.launch
import javax.inject.Inject

class MovieListViewModel @Inject constructor(private val repository: MovieRepository) : ViewModel() {

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> get() = _movies

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> get() = _errorMessage

    fun fetchMoviesByGenre(genreId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.getMoviesByGenre(Constants.API_KEY, genreId)
                val movieList = response.results
                if (movieList.isEmpty()) {
                    _errorMessage.value = "No movies found for this genre."
                } else {
                    _movies.value = movieList
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
