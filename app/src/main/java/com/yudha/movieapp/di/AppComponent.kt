package com.yudha.movieapp.di

import com.yudha.movieapp.ui.genre.GenreListActivity
import com.yudha.movieapp.ui.movie_detail.MovieDetailActivity
import com.yudha.movieapp.ui.movie_list.MovieListActivity
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [NetworkModule::class, ViewModelModule::class])
interface AppComponent {
    fun inject(activity: GenreListActivity)
    fun inject(activity: MovieListActivity)
    fun inject(activity: MovieDetailActivity)
}
