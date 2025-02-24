package xyz.philei.ddnsupdater.di

import android.content.Context
import androidx.room.Room
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import xyz.philei.ddnsupdater.data.repository.HostDatabase
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.HostSettingsDao
import xyz.philei.ddnsupdater.data.repository.HostStatusDao
import xyz.philei.ddnsupdater.data.repository.HostStatusLogDao
import xyz.philei.ddnsupdater.util.Constants.DATABASE_NAME

@Module
object DatabaseModule {
    @Single
    fun provideDatabase(context: Context) =
        Room
            .databaseBuilder(context, HostDatabase::class.java, DATABASE_NAME)
            .build()

    @Single
    fun provideHostSettingsDao(database: HostDatabase) = database.hostSettingsDao()

    @Single
    fun provideHostStatusDao(database: HostDatabase) = database.hostStatusDao()

    @Single
    fun provideHostStatusLogDao(database: HostDatabase) = database.hostStatusLogDao()

    @Single
    fun provideHostRepository(
        hostSettingsDao: HostSettingsDao,
        hostStatusDao: HostStatusDao,
        hostStatusLogDao: HostStatusLogDao,
    ): HostRepository = HostRepository(hostSettingsDao, hostStatusDao, hostStatusLogDao)
}
