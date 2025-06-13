package xyz.philei.ddnsupdater.util

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import java.util.concurrent.TimeUnit

fun buildUrl(
    provider: HostSettings,
    ipv4: String?,
    ipv6: String?,
): String {
    var url = ""

    when (provider.name) {
        Providers.DUCKDNS.toString() -> {
            url = "https://duckdns.org/update?domains=${provider.domain}&token=${provider.secret}&verbose=true&ip=$ipv4&ipv6=$ipv6"
        }
        Providers.NSUPDATE.toString() -> {
            url = "https://${provider.domain}:${provider.secret}@ipv4.nsupdate.info/nic/update"
        }
        Providers.NOIP.toString() -> {
            url = "https://${provider.username}:${provider.secret}@dynupdate.no-ip.com/nic/update?hostname=${provider.domain}"
        }
        Providers.CUSTOM.toString() -> {
            url = provider.url ?: ""
        }
    }
    return url
}

fun buildUrl(
    provider: HostSettings,
    ipv4: String?,
): String = buildUrl(provider, ipv4, null)

fun buildUrl(provider: HostSettings): String {
    var url =
        when (provider.name) {
            Providers.DUCKDNS.toString() -> {
                "https://duckdns.org/update?domains=${provider.domain}&token=${provider.secret}&verbose=true&ip="
            }

            else -> {
                buildUrl(provider, null, null)
            }
        }
    return url
}

fun scheduleIpUpdateWorker(context: Context) {
    val userPreferencesRepository = UserPreferencesRepository(context)

    CoroutineScope(Dispatchers.IO).launch {
        val workerEnabled = userPreferencesRepository.workerEnabled.first()
        if (workerEnabled == true) {
            Log.d("DynDnsApplication", "Scheduling IP update worker")

            val minutes = userPreferencesRepository.updateWorkerInterval.first() ?: 15

            val constraints =
                Constraints
                    .Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

            val updateWorkRequest =
                PeriodicWorkRequestBuilder<UpdateWorker>(
                    minutes,
                    TimeUnit.MINUTES
                ).setConstraints(constraints)
                    .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "IP_UPDATE_WORK",
                ExistingPeriodicWorkPolicy.REPLACE,
                updateWorkRequest
            )
        }
    }
}
