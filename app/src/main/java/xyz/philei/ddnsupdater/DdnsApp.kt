package xyz.philei.ddnsupdater

import android.app.Application
import android.content.Context
import androidx.work.Configuration
import androidx.work.WorkManager
import org.kodein.di.DI
import org.kodein.di.DIAware
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import xyz.philei.ddnsupdater.di.DatabaseModule
import xyz.philei.ddnsupdater.di.RepositoryModule
import xyz.philei.ddnsupdater.di.UpdateServiceModule
import xyz.philei.ddnsupdater.di.ViewModelModule
import xyz.philei.ddnsupdater.util.UpdateService
import xyz.philei.ddnsupdater.util.UpdateWorkerFactory
import xyz.philei.ddnsupdater.util.scheduleIpUpdateWorker

class DdnsApp :
    Application(),
    DIAware,
    Configuration.Provider
{
    override val di by DI.lazy {
        bindSingleton<Context> { this@DdnsApp }
        import(DatabaseModule.module)
        import(RepositoryModule.module)
        import(ViewModelModule.module)
        import(UpdateServiceModule.module)
    }

    private val hostRepository: HostRepository by instance()
    private val updateService: UpdateService by instance()
    private val userPreferencesRepository: UserPreferencesRepository by instance()

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(UpdateWorkerFactory(hostRepository, updateService))
            .build()

    override fun onCreate() {
        super.onCreate()
        scheduleIpUpdateWorker(this)
    }
}
