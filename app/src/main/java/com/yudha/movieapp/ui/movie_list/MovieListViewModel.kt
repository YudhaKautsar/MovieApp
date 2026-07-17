package com.yudha.movieapp.ui.movie_list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yudha.movieapp.data.model.Movie
import com.yudha.movieapp.data.model.MovieResponse
import com.yudha.movieapp.data.repository.MovieRepository
import com.yudha.movieapp.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MovieListViewModel : ViewModel() {
    private val repository = MovieRepository()

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> get() = _movies

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> get() = _errorMessage

    fun fetchMoviesByGenre(genreId: Int) {
        _isLoading.value = true
        repository.getMoviesByGenre(Constants.API_KEY, genreId).enqueue(object : Callback<MovieResponse> {
            override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    val movieList = response.body()?.results ?: emptyList()
                    if (movieList.isEmpty()) {
                        _errorMessage.value = "No movies found for this genre."
                    } else {
                        _movies.value = movieList
                    }
                } else {
                    _errorMessage.value = "Error: ${response.message()}"
                }
            }

            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "Network Error: ${t.localizedMessage}"
            }
        })
    }
}
