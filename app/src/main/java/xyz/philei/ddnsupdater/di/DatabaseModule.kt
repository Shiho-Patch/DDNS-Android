package xyz.philei.ddnsupdater.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import xyz.philei.ddnsupdater.data.repository.HostDatabase
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.HostSettingsDao
import xyz.philei.ddnsupdater.data.repository.HostStatusDao
import xyz.philei.ddnsupdater.data.repository.HostStatusLogDao
import xyz.philei.ddnsupdater.util.Constants.DATABASE_NAME
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Singleton
    @Provides
    fun provideDatabase(
        @ApplicationContext context: Context,
    ) = Room
        .databaseBuilder(context, HostDatabase::class.java, DATABASE_NAME)
        .fallbackToDestructiveMigration() // this is for testing
        .build()

    @Singleton
    @Provides
    fun provideHostSettingsDao(database: HostDatabase) = database.hostSettingsDao()

    @Singleton
    @Provides
    fun provideHostStatusDao(database: HostDatabase) = database.hostStatusDao()

    @Singleton
    @Provides
    fun provideHostStatusLogDao(database: HostDatabase) = database.hostStatusLogDao()

    @Singleton
    @Provides
    fun provideHostRepository(
        hostSettingsDao: HostSettingsDao,
        hostStatusDao: HostStatusDao,
        hostStatusLogDao: HostStatusLogDao,
    ): HostRepository = HostRepository(hostSettingsDao, hostStatusDao, hostStatusLogDao)
}
