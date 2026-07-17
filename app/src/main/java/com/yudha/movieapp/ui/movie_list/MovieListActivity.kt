package com.yudha.movieapp.ui.movie_list

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.yudha.movieapp.MovieApplication
import com.yudha.movieapp.base.BaseActivity
import com.yudha.movieapp.databinding.ActivityMovieListBinding
import com.yudha.movieapp.ui.movie_detail.MovieDetailActivity
import javax.inject.Inject

class MovieListActivity : BaseActivity<ActivityMovieListBinding>() {

    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory

    private val viewModel: MovieListViewModel by viewModels { viewModelFactory }
    private val movieAdapter by lazy { MovieAdapter() }

    private val genreId by lazy { intent.getIntExtra(EXTRA_GENRE_ID, INVALID_ID) }
    private val genreName by lazy { intent.getStringExtra(EXTRA_GENRE_NAME) ?: DEFAULT_TITLE }

    override fun inflateBinding(layoutInflater: LayoutInflater): ActivityMovieListBinding {
        return ActivityMovieListBinding.inflate(layoutInflater)
    }

    override fun setupView() {
        (application as MovieApplication).appComponent.inject(this)

        initUI()
        observeViewModel()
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
            viewModel.fetchMoviesByGenre(id)
        } ?: run {
            showError("Invalid Genre ID. Data cannot be loaded.")
        }
    }

    private fun observeViewModel() {
        viewModel.movies.observe(this) { movies ->
            showContent()
            movieAdapter.setData(movies)
        }

        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) showLoading()
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                showError(message)
            }
        }
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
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

    companion object {
        const val EXTRA_GENRE_ID = "extra_genre_id"
        const val EXTRA_GENRE_NAME = "extra_genre_name"

        private const val INVALID_ID = -1
        private const val DEFAULT_TITLE = "Movies"
    }
}
