package xyz.philei.ddnsupdater.di

import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository

object RepositoryModule {
    val module =
        DI.Module("RepositoryModule") {
            bindSingleton<HostRepository> { HostRepository(instance(), instance(), instance()) }
            bindSingleton<UserPreferencesRepository> { UserPreferencesRepository(instance()) }
        }
}
