package xyz.philei.ddnsupdater

import android.app.Application

class DdnsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.provide(this)
    }
}
