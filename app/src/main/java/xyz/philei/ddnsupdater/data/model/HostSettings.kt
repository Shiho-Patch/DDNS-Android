package xyz.philei.ddnsupdater.data.model

import androidx.annotation.Nullable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "host_settings")
data class HostSettings(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "domain")
    val domain: String,
    @ColumnInfo(name = "secret")
    val secret: String,
    @Nullable
    @ColumnInfo(name = "status")
    val status: String?,
    @Nullable
    @ColumnInfo(name = "current_ip")
    val currentIp: String?,
)
