package com.yudha.movieapp

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.yudha.movieapp.adapter.GenreAdapter
import com.yudha.movieapp.base.BaseActivity
import com.yudha.movieapp.data.model.GenreResponse
import com.yudha.movieapp.data.repository.MovieRepository
import com.yudha.movieapp.databinding.ActivityGenreBinding
import com.yudha.movieapp.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GenreListActivity : BaseActivity<ActivityGenreBinding>() {

    private val repository = MovieRepository()
    private val genreAdapter by lazy { GenreAdapter() }

    override fun inflateBinding(layoutInflater: LayoutInflater): ActivityGenreBinding {
        return ActivityGenreBinding.inflate(layoutInflater)
    }

    override fun setupView() {
        setupToolbar(binding.toolbar, "Movie Genres", showBackButton = false)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        fetchGenres()
    }

    private fun setupRecyclerView() {
        binding.rvGenres.adapter = genreAdapter
        genreAdapter.onItemClick = { genre ->
            val intent = Intent(this, MovieListActivity::class.java).apply {
                putExtra(MovieListActivity.EXTRA_GENRE_ID, genre.id)
                putExtra(MovieListActivity.EXTRA_GENRE_NAME, genre.name)
            }
            startActivity(intent)
        }
    }

    private fun fetchGenres() {
        binding.progressBar.visibility = View.VISIBLE

        repository.getGenres(Constants.API_KEY).enqueue(object : Callback<GenreResponse> {
            override fun onResponse(call: Call<GenreResponse>, response: Response<GenreResponse>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val genres = response.body()?.genres ?: emptyList()
                    genreAdapter.setData(genres)
                } else {
                    showToast("Error: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<GenreResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                showToast("Failed to fetch data: ${t.message}")
            }
        })
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
