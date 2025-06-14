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
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private const val DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss"

class UpdateService(
    private val hostRepository: HostRepository,
    userPreferencesRepository: UserPreferencesRepository,
) {
    private val loggingEnabled = userPreferencesRepository.loggingEnabled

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
                        val initialDeviceIpv4 = if (host.useIpv4) getCurrentDeviceIp(host) else null
                        val initialDeviceIpv6 = if (host.useIpv6) getCurrentDeviceIpv6(host) else null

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
                                val status = hostRepository.getHostStatusById(host.id).firstOrNull()

                                // parse IP address from reply
                                val ipRegex = Regex("""(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})""")
                                val ipv6Regex = Regex("""(\w{1,4}:\w{1,4}:\w{1,4}:\w{1,4})""")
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

    suspend fun getCurrentDeviceIp(host: HostSettings): String =
        coroutineScope {
            try {
                RetrofitClient.create().getIp("https://api.ipify.org")
            } catch (e: Exception) {
                Log.e("UpdateService", "Error getting IP for host ${host.id}: ${e.message}", e)
                throw e
            }
        }

    suspend fun getCurrentDeviceIpv6(host: HostSettings): String =
        coroutineScope {
            try {
                RetrofitClient.create().getIp("https://api6.ipify.org")
            } catch (e: Exception) {
                Log.e("UpdateService", "Error getting IP for host ${host.id}: ${e.message}", e)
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
