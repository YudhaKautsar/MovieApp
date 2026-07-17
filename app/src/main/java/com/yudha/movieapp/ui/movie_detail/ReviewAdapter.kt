package com.yudha.movieapp.ui.movie_detail

import android.view.LayoutInflater
import android.view.ViewGroup
import com.yudha.movieapp.base.BaseAdapter
import com.yudha.movieapp.data.model.Review
import com.yudha.movieapp.databinding.ItemReviewBinding

class ReviewAdapter : BaseAdapter<Review, ItemReviewBinding>() {
    override fun inflateBinding(layoutInflater: LayoutInflater, parent: ViewGroup): ItemReviewBinding {
        return ItemReviewBinding.inflate(layoutInflater, parent, false)
    }

    override fun bind(binding: ItemReviewBinding, item: Review) {
        binding.tvAuthor.text = item.author
        binding.tvContent.text = item.content
    }
}
