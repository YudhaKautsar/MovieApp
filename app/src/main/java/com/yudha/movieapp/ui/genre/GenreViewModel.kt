package com.yudha.movieapp.ui.genre

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yudha.movieapp.data.model.Genre
import com.yudha.movieapp.data.repository.MovieRepository
import com.yudha.movieapp.utils.Constants
import kotlinx.coroutines.launch
import javax.inject.Inject

class GenreViewModel @Inject constructor(private val repository: MovieRepository) : ViewModel() {

    private val _genres = MutableLiveData<List<Genre>>()
    val genres: LiveData<List<Genre>> get() = _genres

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> get() = _errorMessage

    fun fetchGenres() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.getGenres(Constants.API_KEY)
                _genres.value = response.genres
            } catch (e: Exception) {
                _errorMessage.value = "Failed to fetch data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
