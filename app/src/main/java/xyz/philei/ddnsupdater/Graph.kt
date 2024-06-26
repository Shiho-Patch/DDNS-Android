package xyz.philei.ddnsupdater

import android.content.Context
import androidx.room.Room
import xyz.philei.ddnsupdater.data.repository.HostDatabase
import xyz.philei.ddnsupdater.di.DatabaseModule

object Graph {
    lateinit var database: HostDatabase

    val hostSettingsDao by lazy {
        DatabaseModule.provideSettingsDao(database)
    }

    val hostStatusDao by lazy {
        DatabaseModule.provideHostStatusDao(database)
    }

    fun provide(context: Context) {
        database =
            Room.databaseBuilder(context, HostDatabase::class.java, "hosts.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
