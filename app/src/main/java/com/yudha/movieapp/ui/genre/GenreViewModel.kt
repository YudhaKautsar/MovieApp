package com.yudha.movieapp.ui.genre

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yudha.movieapp.data.model.Genre
import com.yudha.movieapp.data.model.GenreResponse
import com.yudha.movieapp.data.repository.MovieRepository
import com.yudha.movieapp.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GenreViewModel : ViewModel() {
    private val repository = MovieRepository()

    private val _genres = MutableLiveData<List<Genre>>()
    val genres: LiveData<List<Genre>> get() = _genres

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> get() = _errorMessage

    fun fetchGenres() {
        _isLoading.value = true
        repository.getGenres(Constants.API_KEY).enqueue(object : Callback<GenreResponse> {
            override fun onResponse(call: Call<GenreResponse>, response: Response<GenreResponse>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _genres.value = response.body()?.genres ?: emptyList()
                } else {
                    _errorMessage.value = "Error: ${response.message()}"
                }
            }

            override fun onFailure(call: Call<GenreResponse>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "Failed to fetch data: ${t.message}"
            }
        })
    }
}
