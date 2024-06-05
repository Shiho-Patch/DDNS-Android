package xyz.philei.ddnsupdater

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DdnsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.provide(this)
    }
}
