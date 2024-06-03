package xyz.philei.ddnsupdater.data.repository

import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.data.model.HostStatus

class HostStatusRepository(private val hostStatusDao: HostStatusDao) {
    fun getHostStatusById(id: Long): Flow<HostStatus> = hostStatusDao.getHostStatusById(id)

    suspend fun addHostStatus(hostStatus: HostStatus) = hostStatusDao.addHostStatus(hostStatus)

    suspend fun updateHostStatus(hostStatus: HostStatus) = hostStatusDao.updateHostStatus(hostStatus)
}
