package xyz.philei.ddnsupdater.data.repository

import androidx.room.Database
import androidx.room.RoomDatabase
import xyz.philei.ddnsupdater.data.model.HostSettings

@Database(
    entities = [HostSettings::class],
    version = 2,
    exportSchema = false
)
abstract class HostDatabase : RoomDatabase() {
    abstract fun hostSettingsDao(): HostSettingsDao
}
