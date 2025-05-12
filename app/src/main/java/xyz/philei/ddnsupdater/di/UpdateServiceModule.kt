package xyz.philei.ddnsupdater.di

import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import xyz.philei.ddnsupdater.util.UpdateService

object UpdateServiceModule {
    val module =
        DI.Module("UpdateServiceModule") {
            bindSingleton {
                UpdateService(instance(), instance())
            }
        }
}
