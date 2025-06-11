package xyz.philei.ddnsupdater.data.model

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
    @ColumnInfo(name = "status")
    val status: Long,
    @ColumnInfo(name = "username")
    val username: String? = null,
    @ColumnInfo(name = "url")
    val url: String? = null,
    @ColumnInfo(name = "use_ipv4", defaultValue = "true")
    val useIpv4: Boolean = true,
    @ColumnInfo(name = "use_ipv6", defaultValue = "false")
    val useIpv6: Boolean = false,
)
