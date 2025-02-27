package xyz.philei.ddnsupdater

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import xyz.philei.ddnsupdater.di.DatabaseModule
import xyz.philei.ddnsupdater.ui.home.MainViewModel
import xyz.philei.ddnsupdater.util.UpdateService
import xyz.philei.ddnsupdater.util.scheduleIpUpdateWorker

class DdnsApp : Application() {
    private val database by lazy { DatabaseModule.provideDatabase(this) }

    private val appModule =
        module {
            single { database.hostStatusDao() }
            single { database.hostSettingsDao() }
            single { database.hostStatusLogDao() }
            single { HostRepository(get(), get(), get()) }
            single { UserPreferencesRepository(this@DdnsApp) }
            single { UpdateService(get(), get()) }
            viewModel { MainViewModel(get(), get(), get()) }
        }

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@DdnsApp)
            modules(appModule)
        }
        scheduleIpUpdateWorker(this)
    }
}
