package xyz.philei.ddnsupdater.util

import android.util.Log
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.data.model.HostSettings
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
                        val client = RetrofitClient.create()
                        val url = buildUrl(host)
                        val response = client.updateIp(url)
                        val status = hostRepository.getHostStatusById(host.id).first()
                        hostRepository.updateHostStatus(
                            status.copy(
                                lastUpdate =
                                    LocalDateTime
                                        .now()
                                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                                lastResponse = response,
                                currentIP = resolveIpAddress(host.domain).first()
                            )
                        )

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
