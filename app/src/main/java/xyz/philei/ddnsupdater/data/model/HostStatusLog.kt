package xyz.philei.ddnsupdater.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "host_status_log")
data class HostStatusLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val hostId: Long,
    val log: String,
    val date: String,
)
