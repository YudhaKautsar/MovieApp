package com.yudha.movieapp.ui.genre

import android.view.LayoutInflater
import android.view.ViewGroup
import com.yudha.movieapp.base.BaseAdapter
import com.yudha.movieapp.data.model.Genre
import com.yudha.movieapp.databinding.ItemGenreBinding

class GenreAdapter : BaseAdapter<Genre, ItemGenreBinding>() {
    override fun inflateBinding(layoutInflater: LayoutInflater, parent: ViewGroup): ItemGenreBinding {
        return ItemGenreBinding.inflate(layoutInflater, parent, false)
    }

    override fun bind(binding: ItemGenreBinding, item: Genre) {
        binding.tvGenreName.text = item.name
    }
}
