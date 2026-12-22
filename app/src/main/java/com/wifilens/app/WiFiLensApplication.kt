package com.wifilens.app

import android.app.Application
import com.wifilens.app.di.AppContainer

class WiFiLensApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
