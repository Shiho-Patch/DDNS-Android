package xyz.philei.ddnsupdater.util

import android.util.Log
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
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
    private val userPreferencesRepository: UserPreferencesRepository,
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
                        var status = hostRepository.getHostStatusById(host.id).first()

                        // parse IP address from reply
                        val ipRegex = Regex("""(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})""")
                        val ip = ipRegex.find(response)?.value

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
                            status = hostRepository.getHostStatusById(host.id).first()
                            hostRepository.updateHost(host.copy(status = status.id))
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
                        Log.e("UpdateService", "Error updating IP: ${e.message}")
                        // Check if the error message indicates "No address associated with hostname"
                        if (e.message?.contains("No address associated with hostname", ignoreCase = true) == true &&
                            loggingEnabled.first() == true) {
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
                        callback(Result.failure(e), host.id)
                    }
                }
            }
        }
    }

    /* ---------------------------------------------------------
     * Host status logging
    --------------------------------------------------------- */
    private suspend fun logHostStatus(hostStatusLog: HostStatusLog) {
        hostRepository.addHostStatusLog(hostStatusLog)
    }
}
