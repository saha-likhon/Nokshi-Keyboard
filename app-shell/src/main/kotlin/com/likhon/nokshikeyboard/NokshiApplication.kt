package com.likhon.nokshikeyboard

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NokshiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Thread { runCatching { PackInstaller.loadInstalled(this) } }.start()
    }
}
