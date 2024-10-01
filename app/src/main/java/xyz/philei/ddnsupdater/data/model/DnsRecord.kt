package xyz.philei.ddnsupdater.data.model

data class DnsRecord(
    val type: Int,
    val record: String,
    val ttl: Int,
)
