package xyz.philei.ddnsupdater.util

import android.util.Log
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.model.HostStatusLog
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import xyz.philei.ddnsupdater.ui.settings.IpLookup
import xyz.philei.ddnsupdater.ui.settings.Ipv6Lookup
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private const val DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss"

class UpdateService(
    private val hostRepository: HostRepository,
    userPreferencesRepository: UserPreferencesRepository,
) {
    private val loggingEnabled = userPreferencesRepository.loggingEnabled
    private val ipV4ApiPref = userPreferencesRepository.ipV4Api
    private val ipV6ApiPref = userPreferencesRepository.ipV6Api

    suspend fun updateIp(
        hosts: List<HostSettings>,
        callback: (hostId: Long, overallResult: Result<List<String>>) -> Unit,
    ) {
        coroutineScope {
            hosts.forEach { host ->
                launch {
                    var finalIpv4: String? = null // Store the latest successfully parsed IPv4
                    var finalIpv6: String? = null // Store the latest successfully parsed IPv6
                    val collectedResponses = mutableListOf<String>()
                    var anyRequestFailed = false
                    var lastError: Exception? = null

                    try {
                        val ipv4Api = ipV4ApiPref.first() ?: 1
                        val ipv6Api = ipV6ApiPref.first() ?: 1
                        val initialDeviceIpv4 = if (host.useIpv4) getCurrentDeviceIp(ipv4Api) else null
                        val initialDeviceIpv6 = if (host.useIpv6) getCurrentDeviceIpv6(ipv6Api) else null

                        val client = RetrofitClient.create(host)
                        val urls = buildUpdateUrls(host, initialDeviceIpv4, initialDeviceIpv6)

                        if (urls.isEmpty() && (host.useIpv4 || host.useIpv6)) {
                            Log.w("UpdateService", "No URLs generated for host ${host.id} but IP update was expected.")
                            lastError = IllegalStateException("No update URLs generated for host ${host.name}")
                            anyRequestFailed = true
                        }

                        urls.forEach { url ->
                            try {
                                val response = client.updateIp(url)
                                collectedResponses.add(response)

                                // parse IP address from reply
                                val ipRegex = Regex("""(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})""")
                                val ipv6Regex = Regex("""((([0-9A-Fa-f]{1,4}:){1,6}:)|(([0-9A-Fa-f]{1,4}:){7}))([0-9A-Fa-f]{1,4})""")
                                ipRegex.find(response)?.value?.let { finalIpv4 = it }
                                ipv6Regex.find(response)?.value?.let { finalIpv6 = it }

                                if (loggingEnabled.first() == true) {
                                    logHostStatus(
                                        HostStatusLog(
                                            id = 0L,
                                            hostId = host.id,
                                            log = response,
                                            date =
                                                LocalDateTime
                                                    .now()
                                                    .format(DateTimeFormatter.ofPattern(DATETIME_FORMAT))
                                        )
                                    )
                                }
                            } catch (e: Exception) {
                                Log.e("UpdateService", "Error updating IP for URL $url: ${e.message}", e)
                                collectedResponses.add("Error for $url: ${e.message}") // Add error to responses
                                anyRequestFailed = true
                                lastError = e // Keep the last error

                                // Log individual error
                                if (loggingEnabled.first() == true) {
                                    logHostStatus(
                                        HostStatusLog(
                                            id = 0L,
                                            hostId = host.id,
                                            log = "Error for $url: ${e.message}",
                                            date = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATETIME_FORMAT))
                                        )
                                    )
                                }
                            }
                        }
                        // Update status once after all URL calls for the host
                        val status = hostRepository.getHostStatusById(host.id).firstOrNull()
                        val combinedResponseString = collectedResponses.joinToString(separator = "\n")
                        addOrUpdateStatus(status, host, combinedResponseString, finalIpv4, finalIpv6)

                        if (anyRequestFailed) {
                            callback(host.id, Result.failure(lastError ?: Exception("Unknown error during multi-URL update")))
                        } else {
                            callback(host.id, Result.success(collectedResponses))
                        }
                    } catch (e: Exception) {
                        // Catch errors from getCurrentDeviceIp, buildUpdateUrls
                        Log.e("UpdateService", "Overall error updating IP for host ${host.id}: ${e.message}", e)
                        val status = hostRepository.getHostStatusById(host.id).firstOrNull()
                        // Log the overarching error
                        addOrUpdateStatus(status, host, "Error: ${e.message}", null, null)
                        if (loggingEnabled.first() == true) {
                            logHostStatus(
                                HostStatusLog(
                                    id = 0L,
                                    hostId = host.id,
                                    log = "Overall error: ${e.message}",
                                    date = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATETIME_FORMAT))
                                )
                            )
                        }
                        callback(host.id, Result.failure(e))
                    }
                }
            }
        }
    }

    private suspend fun addOrUpdateStatus(
        status: HostStatus?,
        host: HostSettings,
        combinedResponse: String,
        currentIp: String?,
        currentIpv6: String?,
    ) {
        val now = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATETIME_FORMAT))
        if (status == null) {
            val newStatus =
                HostStatus(
                    id = host.id,
                    lastResponse = combinedResponse,
                    currentIP = currentIp,
                    currentIPv6 = currentIpv6,
                    lastUpdate = now
                )
            hostRepository.addHostStatus(newStatus)
        } else {
            hostRepository.updateHostStatus(
                status.copy(
                    lastUpdate = now,
                    lastResponse = combinedResponse,
                    currentIP = currentIp ?: status.currentIP,
                    currentIPv6 = currentIpv6 ?: status.currentIPv6
                )
            )
        }
    }

    suspend fun getCurrentDeviceIp(ipv4Api: Long): String =
        coroutineScope {
            try {
                val url = IpLookup.entries.find { it.id == ipv4Api }?.url ?: ""
                val ipRegex = Regex("""(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})""")
                ipRegex.find(RetrofitClient.create().getIp(url))?.value ?: ""
            } catch (e: Exception) {
                Log.e("UpdateService", "Error device IP: ${e.message}", e)
                throw e
            }
        }

    suspend fun getCurrentDeviceIpv6(ipv6Api: Long): String =
        coroutineScope {
            try {
                val url = Ipv6Lookup.entries.find { it.id == ipv6Api }?.url ?: ""
                val ipv6Regex = Regex("""((([0-9A-Fa-f]{1,4}:){1,6}:)|(([0-9A-Fa-f]{1,4}:){7}))([0-9A-Fa-f]{1,4})""")
                ipv6Regex.find(RetrofitClient.create().getIp(url))?.value ?: ""
            } catch (e: Exception) {
                Log.e("UpdateService", "Error device IP: ${e.message}", e)
                throw e
            }
        }

    /* ---------------------------------------------------------
     * Host status logging
    --------------------------------------------------------- */
    private suspend fun logHostStatus(hostStatusLog: HostStatusLog) {
        hostRepository.addHostStatusLog(hostStatusLog)
    }
}
