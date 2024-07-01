package xyz.philei.ddnsupdater.data.repository

import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HostRepository
    @Inject
    constructor(
        private val hostSettingsDao: HostSettingsDao,
        private val hostStatusDao: HostStatusDao,
    ) {
        suspend fun addHost(hostSettings: HostSettings) {
            hostSettingsDao.addHost(hostSettings)
        }

        suspend fun updateHost(hostSettings: HostSettings) {
            hostSettingsDao.updateHost(hostSettings)
        }

        suspend fun deleteHost(hostSettings: HostSettings) {
            hostSettingsDao.deleteHost(hostSettings)
        }

        fun getAllHosts(): Flow<List<HostSettings>> {
            return hostSettingsDao.getAllHosts()
        }

        fun getHostById(id: Long): Flow<HostSettings> {
            return hostSettingsDao.getHostById(id)
        }

        fun getHostByName(name: String): Flow<HostSettings> {
            return hostSettingsDao.getHostByName(name)
        }

        suspend fun addHostStatus(hostStatus: HostStatus) {
            hostStatusDao.addHostStatus(hostStatus)
        }

        fun getAllHostStatus(): Flow<List<HostStatus>> {
            return hostStatusDao.getAllHostStatus()
        }

        fun getHostStatusById(id: Long): Flow<HostStatus> {
            return hostStatusDao.getHostStatusById(id)
        }

        suspend fun updateHostStatus(hostStatus: HostStatus) {
            hostStatusDao.updateHostStatus(hostStatus)
        }
    }
