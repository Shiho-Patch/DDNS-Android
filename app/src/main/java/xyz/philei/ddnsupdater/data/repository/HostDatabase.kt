package xyz.philei.ddnsupdater.data.repository

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.model.HostStatusLog

@Database(
    entities = [HostSettings::class, HostStatus::class, HostStatusLog::class],
    version = 10,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9),
        AutoMigration(from = 9, to = 10)
    ]
)
abstract class HostDatabase : RoomDatabase() {
    abstract fun hostSettingsDao(): HostSettingsDao

    abstract fun hostStatusDao(): HostStatusDao

    abstract fun hostStatusLogDao(): HostStatusLogDao
}
