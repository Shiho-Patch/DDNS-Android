package xyz.philei.ddnsupdater.data.repository

import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.data.model.HostStatus

class HostStatusRepository(private val hostStatusDao: HostStatusDao) {
    fun getHostStatusById(id: Long): Flow<HostStatus> = hostStatusDao.getHostStatusById(id)

    fun getAllHostStatus(): Flow<List<HostStatus>> = hostStatusDao.getAllHostStatus()

    suspend fun addHostStatus(hostStatus: HostStatus) = hostStatusDao.addHostStatus(hostStatus)

    suspend fun updateHostStatus(hostStatus: HostStatus) = hostStatusDao.updateHostStatus(hostStatus)

    suspend fun deleteHostStatus(hostStatus: HostStatus) = hostStatusDao.deleteHostStatus(hostStatus)
}
