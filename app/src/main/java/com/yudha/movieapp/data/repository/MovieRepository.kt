package com.yudha.movieapp.data.repository

import com.yudha.movieapp.data.api.ApiService
import com.yudha.movieapp.data.model.GenreResponse
import com.yudha.movieapp.data.model.MovieResponse
import com.yudha.movieapp.data.model.ReviewResponse
import com.yudha.movieapp.data.model.VideoResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepository @Inject constructor(private val apiService: ApiService) {

    suspend fun getGenres(apiKey: String): GenreResponse {
        return apiService.getGenres(apiKey)
    }

    suspend fun getMoviesByGenre(apiKey: String, genreId: Int): MovieResponse {
        return apiService.getMoviesByGenre(apiKey, genreId)
    }

    suspend fun getMovieVideos(movieId: Int, apiKey: String): VideoResponse {
        return apiService.getMovieVideos(movieId, apiKey)
    }

    suspend fun getMovieReviews(movieId: Int, apiKey: String): ReviewResponse {
        return apiService.getMovieReviews(movieId, apiKey)
    }
}
