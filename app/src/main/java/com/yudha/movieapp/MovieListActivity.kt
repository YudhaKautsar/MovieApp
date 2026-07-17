package com.yudha.movieapp

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.yudha.movieapp.adapter.MovieAdapter
import com.yudha.movieapp.base.BaseActivity
import com.yudha.movieapp.data.model.MovieResponse
import com.yudha.movieapp.data.repository.MovieRepository
import com.yudha.movieapp.databinding.ActivityMovieListBinding
import com.yudha.movieapp.utils.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MovieListActivity : BaseActivity<ActivityMovieListBinding>() {

    private val repository = MovieRepository()
    private val movieAdapter by lazy { MovieAdapter() }

    private val genreId by lazy { intent.getIntExtra(EXTRA_GENRE_ID, INVALID_ID) }
    private val genreName by lazy { intent.getStringExtra(EXTRA_GENRE_NAME) ?: DEFAULT_TITLE }

    override fun inflateBinding(layoutInflater: LayoutInflater): ActivityMovieListBinding {
        return ActivityMovieListBinding.inflate(layoutInflater)
    }

    override fun setupView() {
        initUI()
        initData()
    }

    private fun initUI() {
        setupToolbar(binding.toolbar, genreName)
        setupInsets()
        binding.rvMovies.adapter = movieAdapter
        
        movieAdapter.onItemClick = { movie ->
            val intent = Intent(this, MovieDetailActivity::class.java).apply {
                putExtra(MovieDetailActivity.EXTRA_MOVIE, movie)
            }
            startActivity(intent)
        }
        
        binding.btnRetry.setOnClickListener {
            initData()
        }
    }

    private fun initData() {
        genreId.takeIf { it != INVALID_ID }?.let { id ->
            fetchMovies(id)
        } ?: run {
            showError("Invalid Genre ID. Data cannot be loaded.")
        }
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun fetchMovies(id: Int) {
        showLoading()
        repository.getMoviesByGenre(Constants.API_KEY, id).enqueue(object : Callback<MovieResponse> {
            override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                if (response.isSuccessful) {
                    val movies = response.body()?.results ?: emptyList()
                    if (movies.isEmpty()) {
                        showError("No movies found for this genre.")
                    } else {
                        showContent()
                        movieAdapter.setData(movies)
                    }
                } else {
                    showError("Error: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                showError("Network Error: ${t.localizedMessage}")
            }
        })
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.rvMovies.visibility = View.GONE
        binding.errorLayout.visibility = View.GONE
    }

    private fun showContent() {
        binding.progressBar.visibility = View.GONE
        binding.rvMovies.visibility = View.VISIBLE
        binding.errorLayout.visibility = View.GONE
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.rvMovies.visibility = View.GONE
        binding.errorLayout.visibility = View.VISIBLE
        binding.tvErrorMessage.text = message
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_GENRE_ID = "extra_genre_id"
        const val EXTRA_GENRE_NAME = "extra_genre_name"

        private const val INVALID_ID = -1
        private const val DEFAULT_TITLE = "Movies"
    }
}
