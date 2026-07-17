package com.yudha.movieapp.data.repository

import com.yudha.movieapp.data.api.RetrofitClient
import com.yudha.movieapp.data.model.GenreResponse
import com.yudha.movieapp.data.model.MovieResponse
import com.yudha.movieapp.data.model.ReviewResponse
import com.yudha.movieapp.data.model.VideoResponse
import retrofit2.Call

class MovieRepository {
    private val apiService = RetrofitClient.instance

    fun getGenres(apiKey: String): Call<GenreResponse> {
        return apiService.getGenres(apiKey)
    }

    fun getMoviesByGenre(apiKey: String, genreId: Int): Call<MovieResponse> {
        return apiService.getMoviesByGenre(apiKey, genreId)
    }

    fun getMovieVideos(movieId: Int, apiKey: String): Call<VideoResponse> {
        return apiService.getMovieVideos(movieId, apiKey)
    }

    fun getMovieReviews(movieId: Int, apiKey: String): Call<ReviewResponse> {
        return apiService.getMovieReviews(movieId, apiKey)
    }
}
