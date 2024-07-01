package xyz.philei.ddnsupdater.data.repository

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.data.model.HostSettings

@Dao
interface HostSettingsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addHost(hostSettings: HostSettings)

    @Query("SELECT * FROM host_settings")
    fun getAllHosts(): Flow<List<HostSettings>>

    @Query("SELECT * FROM host_settings WHERE id = :id")
    fun getHostById(id: Long): Flow<HostSettings>

    @Query("SELECT * FROM host_settings WHERE name = :name")
    fun getHostByName(name: String): Flow<HostSettings>

    @Update
    suspend fun updateHost(hostSettings: HostSettings)

    @Delete
    suspend fun deleteHost(hostSettings: HostSettings)
}
