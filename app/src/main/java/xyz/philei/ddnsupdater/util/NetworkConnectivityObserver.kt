package xyz.philei.ddnsupdater.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class NetworkConnectivityObserver(
    private val context: Context,
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun observe(): Flow<Boolean> =
        callbackFlow {
            val networkCallback =
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        super.onAvailable(network)
                        launch { send(true) }
                    }

                    override fun onLost(network: Network) {
                        super.onLost(network)
                        launch { send(false) }
                    }

                    override fun onCapabilitiesChanged(
                        network: Network,
                        networkCapabilities: NetworkCapabilities,
                    ) {
                        super.onCapabilitiesChanged(network, networkCapabilities)
                        val isInternetAvailable =
                            networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                                (
                                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                                )
                        launch { send(isInternetAvailable) }
                    }
                }

            val initialNetwork = connectivityManager.activeNetwork
            val initialCaps = connectivityManager.getNetworkCapabilities(initialNetwork)
            val isInitiallyConnected =
                if (initialCaps != null) {
                    initialCaps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        (
                            initialCaps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                                initialCaps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                        )
                } else {
                    false
                }
            launch { send(isInitiallyConnected) }

            val networkRequest =
                NetworkRequest
                    .Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                    .build()

            connectivityManager.registerNetworkCallback(networkRequest, networkCallback)

            awaitClose {
                connectivityManager.unregisterNetworkCallback(networkCallback)
            }
        }.distinctUntilChanged()
}
