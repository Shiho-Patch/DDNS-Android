package xyz.philei.ddnsupdater.data.repository

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.data.model.HostStatusLog

@Dao
interface HostStatusLogDao {
    @Insert
    suspend fun addHostStatusLog(hostStatusLog: HostStatusLog)

    @Query("SELECT * FROM host_status_log")
    fun getAllHostStatusLog(): Flow<List<HostStatusLog>>

    @Query("SELECT * FROM host_status_log WHERE hostId = :hostId")
    fun getHostStatusLogByHostId(hostId: Long): Flow<List<HostStatusLog>>

    @Delete
    suspend fun deleteHostStatusLog(hostStatusLog: HostStatusLog)
}
