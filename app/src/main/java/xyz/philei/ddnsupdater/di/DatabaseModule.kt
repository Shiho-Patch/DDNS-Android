package xyz.philei.ddnsupdater.di

import android.content.Context
import androidx.room.Room
import xyz.philei.ddnsupdater.data.repository.HostDatabase
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.HostSettingsDao
import xyz.philei.ddnsupdater.data.repository.HostStatusDao
import xyz.philei.ddnsupdater.data.repository.HostStatusLogDao
import xyz.philei.ddnsupdater.util.Constants.DATABASE_NAME

object DatabaseModule {
    fun provideDatabase(context: Context) =
        Room
            .databaseBuilder(context, HostDatabase::class.java, DATABASE_NAME)
            .build()

    fun provideHostSettingsDao(database: HostDatabase) = database.hostSettingsDao()

    fun provideHostStatusDao(database: HostDatabase) = database.hostStatusDao()

    fun provideHostStatusLogDao(database: HostDatabase) = database.hostStatusLogDao()

    fun provideHostRepository(
        hostSettingsDao: HostSettingsDao,
        hostStatusDao: HostStatusDao,
        hostStatusLogDao: HostStatusLogDao,
    ): HostRepository = HostRepository(hostSettingsDao, hostStatusDao, hostStatusLogDao)
}
