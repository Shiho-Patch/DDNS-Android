package xyz.philei.ddnsupdater

import android.app.Application
import org.kodein.di.DI
import org.kodein.di.DIAware
import org.kodein.di.bindProvider
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import xyz.philei.ddnsupdater.data.repository.HostDatabase
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.HostSettingsDao
import xyz.philei.ddnsupdater.data.repository.HostStatusDao
import xyz.philei.ddnsupdater.data.repository.HostStatusLogDao
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import xyz.philei.ddnsupdater.di.DatabaseModule
import xyz.philei.ddnsupdater.ui.home.MainViewModel

class DdnsApp :
    Application(),
    DIAware {
    override val di by DI.lazy {
        bindSingleton<HostDatabase> { DatabaseModule.provideDatabase(this@DdnsApp) }
        bindSingleton<HostSettingsDao> { instance<HostDatabase>().hostSettingsDao() }
        bindSingleton<HostStatusDao> { instance<HostDatabase>().hostStatusDao() }
        bindSingleton<HostStatusLogDao> { instance<HostDatabase>().hostStatusLogDao() }
        bindSingleton<HostRepository> { HostRepository(instance(), instance(), instance()) }
        bindSingleton<UserPreferencesRepository> { UserPreferencesRepository(this@DdnsApp) }
        bindProvider {
            MainViewModel(
                instance(),
                instance()
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
    }
}
