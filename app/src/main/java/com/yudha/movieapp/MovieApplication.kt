package com.yudha.movieapp

import android.app.Application
import com.yudha.movieapp.di.AppComponent
import com.yudha.movieapp.di.DaggerAppComponent

class MovieApplication : Application() {
    lateinit var appComponent: AppComponent

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.builder().build()
    }
}
