package xyz.philei.ddnsupdater.data.repository

import androidx.room.Database
import androidx.room.RoomDatabase
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus

@Database(
    entities = [HostSettings::class, HostStatus::class],
    version = 3,
    exportSchema = false
)
abstract class HostDatabase : RoomDatabase() {
    abstract fun hostSettingsDao(): HostSettingsDao

    abstract fun hostStatusDao(): HostStatusDao
}
