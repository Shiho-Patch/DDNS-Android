package xyz.philei.ddnsupdater.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "host_status")
data class HostStatus(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0L,
    @ColumnInfo(name = "host_id")
    var hostId: Long,
    @ColumnInfo(name = "status")
    var lastResponse: String? = null,
    @ColumnInfo(name = "ip")
    var currentIP: String? = null,
    @ColumnInfo(name = "last_update")
    var lastUpdate: String? = null,
)
