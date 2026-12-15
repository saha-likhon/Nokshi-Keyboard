package com.yeamin.jolpai

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class JolpaiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Thread { runCatching { PackInstaller.loadInstalled(this) } }.start()
    }
}
