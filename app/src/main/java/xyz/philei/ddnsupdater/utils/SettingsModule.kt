package xyz.philei.ddnsupdater.utils

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
class SettingsModule {
    @Provides
    fun provideDataStoreUtil(
        @ApplicationContext context: Context,
    ): DataStoreUtil = DataStoreUtil(context)
}
