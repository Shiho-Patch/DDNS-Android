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
        callback: (Result<String>, Long) -> Unit,
    ) {
        coroutineScope {
            hosts.forEach { host ->
                launch {
                    try {
                        var ipv4 = getCurrentDeviceIp(host)
                        var ipv6 = getCurrentDeviceIpv6(host)
                        val client = RetrofitClient.create(host)
                        val url = buildUrl(host, ipv4, ipv6)
                        val response = client.updateIp(url)
                        val status = hostRepository.getHostStatusById(host.id).firstOrNull()

                        // parse IP address from reply
                        val ipRegex = Regex("""(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})""")
                        val ipv6Regex = Regex("""(\w{1,4}:\w{1,4}:\w{1,4}:\w{1,4})""")
                        ipv4 = ipRegex.find(response)?.value ?: ""
                        ipv6 = ipv6Regex.find(response)?.value ?: ""

                        addOrUpdateStatus(status, host, response, ipv4, ipv6)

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

                        callback(Result.success(response), host.id)
                    } catch (e: Exception) {
                        Log.e("UpdateService", "Error updating IP: ${e.message}", e)
                        // Check if the error message indicates "No address associated with hostname"
                        if (e.message?.contains("No address associated with hostname", ignoreCase = true) == true) {
                            var status = hostRepository.getHostStatusById(host.id).firstOrNull()
                            addOrUpdateStatus(status, host, e.message!!)

                            if (loggingEnabled.first() == true) {
                                logHostStatus(
                                    HostStatusLog(
                                        id = 0L,
                                        hostId = host.id,
                                        log = "Error updating IP: ${e.message}",
                                        date =
                                            LocalDateTime
                                                .now()
                                                .format(DateTimeFormatter.ofPattern(DATETIME_FORMAT))
                                    )
                                )
                            }
                        }
                        callback(Result.failure(e), host.id)
                    }
                }
            }
        }
    }

    private suspend fun addOrUpdateStatus(
        status: HostStatus?,
        host: HostSettings,
        response: String,
    ) {
        if (status == null) {
            hostRepository.addHostStatus(
                HostStatus(
                    id = host.id,
                    lastResponse = response,
                    lastUpdate =
                        LocalDateTime
                            .now()
                            .format(DateTimeFormatter.ofPattern(DATETIME_FORMAT))
                )
            )
            hostRepository.getHostStatusById(host.id).first()?.let {
                hostRepository.updateHost(
                    host.copy(status = it.id)
                )
            }
        } else {
            hostRepository.updateHostStatus(
                status.copy(
                    lastUpdate =
                        LocalDateTime
                            .now()
                            .format(DateTimeFormatter.ofPattern(DATETIME_FORMAT)),
                    lastResponse = response
                )
            )
        }
    }

    private suspend fun addOrUpdateStatus(
        status: HostStatus?,
        host: HostSettings,
        response: String,
        ip: String?,
        ipv6: String?,
    ) {
        if (status == null) {
            hostRepository.addHostStatus(
                HostStatus(
                    id = host.id,
                    lastResponse = response,
                    currentIP = ip,
                    currentIPv6 = ipv6,
                    lastUpdate =
                        LocalDateTime
                            .now()
                            .format(DateTimeFormatter.ofPattern(DATETIME_FORMAT))
                )
            )
            hostRepository.getHostStatusById(host.id).first()?.let {
                hostRepository.updateHost(
                    host.copy(status = it.id)
                )
            }
        } else {
            hostRepository.updateHostStatus(
                status.copy(
                    lastUpdate =
                        LocalDateTime
                            .now()
                            .format(DateTimeFormatter.ofPattern(DATETIME_FORMAT)),
                    lastResponse = response,
                    currentIP = ip,
                    currentIPv6 = ipv6
                )
            )
        }
    }

    suspend fun getCurrentDeviceIp(host: HostSettings): String =
        coroutineScope {
            try {
                // Consider using a specific dispatcher if this is a blocking IO call
                // launch(Dispatchers.IO) { ... }
                RetrofitClient.create().getIp("https://api.ipify.org")
            } catch (e: Exception) {
                Log.e("UpdateService", "Error getting IP for host ${host.id}: ${e.message}", e)
                throw e // Re-throw the exception to be caught by the caller
            }
        }

    suspend fun getCurrentDeviceIpv6(host: HostSettings): String =
        coroutineScope {
            try {
                // Consider using a specific dispatcher if this is a blocking IO call
                // launch(Dispatchers.IO) { ... }
                RetrofitClient.create().getIp("https://api6.ipify.org")
            } catch (e: Exception) {
                Log.e("UpdateService", "Error getting IP for host ${host.id}: ${e.message}", e)
                throw e // Re-throw the exception to be caught by the caller
            }
        }

    /* ---------------------------------------------------------
     * Host status logging
    --------------------------------------------------------- */
    private suspend fun logHostStatus(hostStatusLog: HostStatusLog) {
        hostRepository.addHostStatusLog(hostStatusLog)
    }
}
