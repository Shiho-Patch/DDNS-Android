package xyz.philei.ddnsupdater.data.repository

import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.data.model.HostSettings

class HostSettingsRepository(private val hostSettingsDao: HostSettingsDao) {
    fun getAllHosts(): Flow<List<HostSettings>> = hostSettingsDao.getAllHosts()

    fun getHostById(id: Long): Flow<HostSettings> = hostSettingsDao.getHostById(id)

    fun getHostByName(name: String): Flow<HostSettings> = hostSettingsDao.getHostByName(name)

    suspend fun addHost(hostSettings: HostSettings) = hostSettingsDao.addHost(hostSettings)

    suspend fun updateHost(hostSettings: HostSettings) = hostSettingsDao.updateHost(hostSettings)

    suspend fun deleteHost(hostSettings: HostSettings) = hostSettingsDao.deleteHost(hostSettings)
}
