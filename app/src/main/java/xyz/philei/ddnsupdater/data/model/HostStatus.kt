package xyz.philei.ddnsupdater.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "host_status")
data class HostStatus(
    @PrimaryKey
    var id: Long = 0L,
    @ColumnInfo(name = "status")
    var lastResponse: String? = null,
    @ColumnInfo(name = "ip")
    var currentIP: String? = null,
    @ColumnInfo(name = "last_update")
    var lastUpdate: String? = null,
    @ColumnInfo(name = "ipv6")
    var currentIPv6: String? = null,
)
