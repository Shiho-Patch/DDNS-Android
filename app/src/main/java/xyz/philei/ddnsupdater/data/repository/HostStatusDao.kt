package xyz.philei.ddnsupdater.data.repository

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.data.model.HostStatus

@Dao
interface HostStatusDao {
    @Insert
    suspend fun addHostStatus(hostStatus: HostStatus)

    @Query("SELECT * FROM host_status WHERE id = :id")
    fun getHostStatusById(id: Long): Flow<HostStatus?>

    @Query("SELECT * FROM host_status")
    fun getAllHostStatus(): Flow<List<HostStatus>>

    @Update
    suspend fun updateHostStatus(hostSettings: HostStatus)

    @Delete
    suspend fun deleteHostStatus(hostStatus: HostStatus)
}
