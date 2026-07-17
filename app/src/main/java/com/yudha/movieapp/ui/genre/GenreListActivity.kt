package com.yudha.movieapp.ui.genre

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.yudha.movieapp.MovieApplication
import com.yudha.movieapp.base.BaseActivity
import com.yudha.movieapp.databinding.ActivityGenreBinding
import com.yudha.movieapp.ui.movie_list.MovieListActivity
import javax.inject.Inject

class GenreListActivity : BaseActivity<ActivityGenreBinding>() {

    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory
    
    private val viewModel: GenreViewModel by viewModels { viewModelFactory }
    private val genreAdapter by lazy { GenreAdapter() }

    override fun inflateBinding(layoutInflater: LayoutInflater): ActivityGenreBinding {
        return ActivityGenreBinding.inflate(layoutInflater)
    }

    override fun setupView() {
        (application as MovieApplication).appComponent.inject(this)

        setupToolbar(binding.toolbar, "Movie Genres", showBackButton = false)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        observeViewModel()
        viewModel.fetchGenres()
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

    private fun observeViewModel() {
        viewModel.genres.observe(this) { genres ->
            genreAdapter.setData(genres)
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message != null && message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
