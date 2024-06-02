package xyz.philei.ddnsupdater

import android.content.Context
import androidx.room.Room
import xyz.philei.ddnsupdater.data.repository.HostDatabase
import xyz.philei.ddnsupdater.data.repository.HostSettingsRepository

object Graph {
    lateinit var database: HostDatabase

    val hostSettingsRepository by lazy {
        HostSettingsRepository(database.hostSettingsDao())
    }

    fun provide(context: Context) {
        database =
            Room.databaseBuilder(context, HostDatabase::class.java, "hosts.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
