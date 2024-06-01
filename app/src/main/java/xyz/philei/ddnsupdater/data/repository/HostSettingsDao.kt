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
abstract class HostSettingsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun addHost(hostSettings: HostSettings)

    @Query("SELECT * FROM host_settings")
    abstract fun getAllHosts(): Flow<List<HostSettings>>

    @Query("SELECT * FROM host_settings WHERE name = :id")
    abstract fun getHostById(id: Long): Flow<HostSettings>

    @Query("SELECT * FROM host_settings WHERE name = :name")
    abstract fun getHostByName(name: String): Flow<HostSettings>

    @Update
    abstract suspend fun updateHost(hostSettings: HostSettings)

    @Delete
    abstract suspend fun deleteHost(hostSettings: HostSettings)
}
