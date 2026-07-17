package com.yudha.movieapp.data.model

import com.google.gson.annotations.SerializedName

data class Video(
    @SerializedName("id") val id: String,
    @SerializedName("key") val key: String,
    @SerializedName("name") val name: String,
    @SerializedName("site") val site: String,
    @SerializedName("type") val type: String
)

data class VideoResponse(
    @SerializedName("results") val results: List<Video>
)

data class Review(
    @SerializedName("id") val id: String,
    @SerializedName("author") val author: String,
    @SerializedName("content") val content: String,
    @SerializedName("url") val url: String
)

data class ReviewResponse(
    @SerializedName("results") val results: List<Review>
)
