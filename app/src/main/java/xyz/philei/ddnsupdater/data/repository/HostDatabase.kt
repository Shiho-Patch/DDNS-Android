package xyz.philei.ddnsupdater.data.repository

import androidx.room.Database
import androidx.room.RoomDatabase
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.model.HostStatusLog

@Database(
    entities = [HostSettings::class, HostStatus::class, HostStatusLog::class],
    version = 6,
    exportSchema = false
)
abstract class HostDatabase : RoomDatabase() {
    abstract fun hostSettingsDao(): HostSettingsDao

    abstract fun hostStatusDao(): HostStatusDao

    abstract fun hostStatusLogDao(): HostStatusLogDao
}
