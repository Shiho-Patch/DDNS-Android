package xyz.philei.ddnsupdater.util

import android.util.Log
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.repository.HostRepository
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class UpdateService(
    private val hostRepository: HostRepository,
) {
    suspend fun updateAllHosts() {
        try {
            val hosts = hostRepository.getAllHosts().first()
            hosts.forEach { host ->
                updateIp(host)
            }
        } catch (e: Exception) {
            Log.e("DynDnsService", "Error updating all hosts: ${e.message}")
        }
    }

    suspend fun updateIp(host: HostSettings) {
        try {
            var status = hostRepository.getHostStatusById(host.id).firstOrNull()
            val reply = RetrofitClient.create(host).updateIp(buildUrl(host))

            Log.d("DynDnsService", "Reply: $reply")

            if (status == null) {
                hostRepository.addHostStatus(
                    HostStatus(
                        id = host.id,
                        lastResponse = reply,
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
                        lastResponse = reply,
                        lastUpdate =
                            LocalDateTime
                                .now()
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    )
                )
            }
        } catch (e: Exception) {
            Log.e("DynDnsService", "Error updating host ${host.name}: ${e.message}")
        }
    }
}
