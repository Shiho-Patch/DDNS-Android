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
                        val client = RetrofitClient.create(host)
                        val url = buildUrl(host)
                        val response = client.updateIp(url)
                        val status = hostRepository.getHostStatusById(host.id).firstOrNull()

                        // parse IP address from reply
                        val ipRegex = Regex("""(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})""")
                        val ip = ipRegex.find(response)?.value

                        addOrUpdateStatus(status, host, response, ip)

                        if (loggingEnabled.first() == true) {
                            logHostStatus(
                                HostStatusLog(
                                    id = 0L,
                                    hostId = host.id,
                                    log = response,
                                    date =
                                        LocalDateTime
                                            .now()
                                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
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
                                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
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
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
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
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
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
    ) {
        if (status == null) {
            hostRepository.addHostStatus(
                HostStatus(
                    id = host.id,
                    lastResponse = response,
                    currentIP = ip,
                    lastUpdate =
                        LocalDateTime
                            .now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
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
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    lastResponse = response,
                    currentIP = ip
                )
            )
        }
    }

    /* ---------------------------------------------------------
     * Host status logging
    --------------------------------------------------------- */
    private suspend fun logHostStatus(hostStatusLog: HostStatusLog) {
        hostRepository.addHostStatusLog(hostStatusLog)
    }
}
