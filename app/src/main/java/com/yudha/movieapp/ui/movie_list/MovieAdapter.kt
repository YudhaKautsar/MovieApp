package com.yudha.movieapp.ui.movie_list

import android.view.LayoutInflater
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.yudha.movieapp.base.BaseAdapter
import com.yudha.movieapp.data.model.Movie
import com.yudha.movieapp.databinding.ItemMovieBinding
import java.util.Locale

class MovieAdapter : BaseAdapter<Movie, ItemMovieBinding>() {
    override fun inflateBinding(layoutInflater: LayoutInflater, parent: ViewGroup): ItemMovieBinding {
        return ItemMovieBinding.inflate(layoutInflater, parent, false)
    }

    override fun bind(binding: ItemMovieBinding, item: Movie) {
        binding.tvTitle.text = item.title
        binding.tvOverview.text = item.overview
        binding.tvRating.text = String.format(Locale.getDefault(), "%.1f", item.voteAverage)
        
        val imageUrl = "https://image.tmdb.org/t/p/w500${item.posterPath}"
        Glide.with(binding.ivPoster.context)
            .load(imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(binding.ivPoster)
    }
}
