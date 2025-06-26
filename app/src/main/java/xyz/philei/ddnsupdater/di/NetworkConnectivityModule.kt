package xyz.philei.ddnsupdater.di

import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import xyz.philei.ddnsupdater.util.NetworkConnectivityObserver

class NetworkConnectivityModule {
    val module =
        DI.Module("NetworkConnectivityModule") {
            bindSingleton<NetworkConnectivityObserver> { NetworkConnectivityObserver(instance()) }
        }
}
