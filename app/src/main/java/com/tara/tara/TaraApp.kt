package com.tara.tara

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TaraApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: TaraApp
            private set
    }
}