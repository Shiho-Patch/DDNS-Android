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
import xyz.philei.ddnsupdater.data.model.IpUpdateCapability
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import java.util.concurrent.TimeUnit

/**
 * Builds the update URL(s) based on the provider's capabilities.
 *
 * @param host The host settings including its IP update capability.
 * @param ipv4 The IPv4 address to update. Can be null if not updating IPv4.
 * @param ipv6 The IPv6 address to update. Can be null if not updating IPv6.
 * @return A list of URLs. This list might contain one or two URLs depending on the provider.
 *         Returns an empty list if no URL can be constructed (e.g., for CUSTOM with no URL defined).
 */
fun buildUpdateUrls(
    host: HostSettings,
    ipv4: String?,
    ipv6: String?,
): List<String> {
    val urls = mutableListOf<String>()

    when (Providers.valueOf(host.name).capability) {
        IpUpdateCapability.IPV4_ONLY -> {
            if (ipv4 != null) {
                buildSingleUrl(host, ipv4, null)?.let { urls.add(it) }
            }
        }
        IpUpdateCapability.IPV6_ONLY -> {
            if (ipv6 != null) {
                buildSingleUrl(host, null, ipv6)?.let { urls.add(it) }
            }
        }
        IpUpdateCapability.IPV4_AND_IPV6_COMBINED -> {
            // Only add URL if at least one IP is provided
            if (ipv4 != null || ipv6 != null) {
                buildSingleUrl(host, ipv4, ipv6)?.let { urls.add(it) }
            }
        }
        IpUpdateCapability.IPV4_AND_IPV6_SEPARATE -> {
            if (ipv4 != null) {
                buildSingleUrl(host, ipv4, null, ipType = "ipv4")?.let { urls.add(it) }
            }
            if (ipv6 != null) {
                buildSingleUrl(host, null, ipv6, ipType = "ipv6")?.let { urls.add(it) }
            }
        }
    }
    return urls
}

/**
 * Helper function to construct a single URL.
 * The `ipType` parameter can be used for providers that require different subdomains/paths for IPv4 vs IPv6.
 * @param host The host settings.
 * @param ipv4 The IPv4 address to update. Can be null if not updating IPv4.
 * @param ipv6 The IPv6 address to update. Can be null if not updating IPv6.
 * @param ipType Optional parameter to specify the type of IP being updated.
 * @return A constructed URL or null if the URL is invalid.
 */
private fun buildSingleUrl(
    host: HostSettings,
    ipv4: String?,
    ipv6: String?,
    ipType: String? = null,
): String? =
    when (host.name) {
        Providers.DUCKDNS.name -> {
            // DuckDNS can take both, or one if the other is null
            val ipParam = ipv4 ?: "" // DuckDNS expects an 'ip' param even if empty for IPv6 only
            val ipv6Param = ipv6 ?: ""
            "https://duckdns.org/update?domains=${host.domain}&token=${host.secret}&verbose=true&ip=$ipParam&ipv6=$ipv6Param"
        }
        Providers.NSUPDATE.name -> {
            when (ipType) {
                "ipv4" -> if (ipv4 != null) "https://${host.domain}:${host.secret}@ipv4.nsupdate.info/nic/update?myip=$ipv4" else null
                "ipv6" -> if (ipv6 != null) "https://${host.domain}:${host.secret}@ipv6.nsupdate.info/nic/update?myip=$ipv6" else null
                else -> {
                    // Fallback or error, though IpUpdateCapability.IPV4_AND_IPV6_SEPARATE should ensure ipType is set
                    null
                }
            }
        }
        Providers.NOIP.name -> {
            when (ipType) {
                "ipv4" -> "https://${host.username}:${host.secret}@dynupdate.no-ip.com/nic/update?hostname=${host.domain}&myip=$ipv4"
                "ipv6" -> "https://${host.username}:${host.secret}@dynupdate.no-ip.com/nic/update?hostname=${host.domain}&myip=$ipv6"
                else -> null
            }
        }
        Providers.OPENDNS.name -> {
            val ipParam = ipv4 ?: ""
            "https://updates.opendns.com/nic/update?hostname=${host.domain}&myip=$ipParam"
        }
        Providers.CUSTOM.name -> {
            // For custom, replace placeholders like {ipv4} and {ipv6}
            var customUrl = host.url
            if (customUrl != null) {
                if (ipv4 != null) customUrl = customUrl.replace("{ipv4}", ipv4, ignoreCase = true)
                if (ipv6 != null) customUrl = customUrl.replace("{ipv6}", ipv6, ignoreCase = true)
                // Remove placeholders if IP is not provided to avoid sending them literally
                customUrl = customUrl.replace("{ipv4}", "", ignoreCase = true)
                customUrl = customUrl.replace("{ipv6}", "", ignoreCase = true)

                // Only return if it's a valid looking URL after replacement (basic check)
                if (customUrl.startsWith("http")) customUrl else null
            } else {
                null
            }
        }
        Providers.HE_DNS.name -> {
            when (ipType) {
                "ipv4" -> "https://dyn.dns.he.net/nic/update?hostname=${host.domain}&password=${host.secret}&myip=$ipv4"
                "ipv6" -> "https://dyn.dns.he.net/nic/update?hostname=${host.domain}&password=${host.secret}&myip=$ipv6"
                else -> null
            }
        }
        else -> null
    }

/**
 * Schedules the IP update worker.
 * @param context The application context.
 */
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
