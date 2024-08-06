package xyz.philei.ddnsupdater.data.repository

import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.model.HostStatusLog
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HostRepository
    @Inject
    constructor(
        private val hostSettingsDao: HostSettingsDao,
        private val hostStatusDao: HostStatusDao,
        private val hostStatusLogDao: HostStatusLogDao,
    ) {
        /** HostSettings
         * this section is for the host settings table
         * **/
        suspend fun addHost(hostSettings: HostSettings) {
            hostSettingsDao.addHost(hostSettings)
        }

        suspend fun updateHost(hostSettings: HostSettings) {
            hostSettingsDao.updateHost(hostSettings)
        }

        suspend fun deleteHost(hostSettings: HostSettings) {
            hostSettingsDao.deleteHost(hostSettings)
        }

        fun getAllHosts(): Flow<List<HostSettings>> = hostSettingsDao.getAllHosts()

        fun getHostById(id: Long): Flow<HostSettings> = hostSettingsDao.getHostById(id)

        fun getHostByName(name: String): Flow<HostSettings> = hostSettingsDao.getHostByName(name)

        /**
         * HostStatus
         * this section is for the host status table
         * **/
        suspend fun addHostStatus(hostStatus: HostStatus) {
            hostStatusDao.addHostStatus(hostStatus)
        }

        fun getAllHostStatus(): Flow<List<HostStatus>> = hostStatusDao.getAllHostStatus()

        fun getHostStatusById(id: Long): Flow<HostStatus> = hostStatusDao.getHostStatusById(id)

        suspend fun updateHostStatus(hostStatus: HostStatus) {
            hostStatusDao.updateHostStatus(hostStatus)
        }

        suspend fun deleteHostStatus(hostStatus: HostStatus) {
            hostStatusDao.deleteHostStatus(hostStatus)
        }

        /** HostStatusLog
         * this section is for the host status log table
         * **/
        suspend fun addHostStatusLog(hostStatusLog: HostStatusLog) {
            hostStatusLogDao.addHostStatusLog(hostStatusLog)
        }

        fun getAllHostStatusLog(): Flow<List<HostStatusLog>> = hostStatusLogDao.getAllHostStatusLog()

        fun getHostStatusLogByHostId(hostId: Long): Flow<List<HostStatusLog>> = hostStatusLogDao.getHostStatusLogByHostId(hostId)

        suspend fun deleteHostStatusLog(hostStatusLog: HostStatusLog) {
            hostStatusLogDao.deleteHostStatusLog(hostStatusLog)
        }
    }
