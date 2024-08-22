package xyz.philei.ddnsupdater.data.model

data class CloudflareDnsRecord(
    val content: String,
    val name: String = "@",
    val proxied: Boolean = true,
    val type: String = "A",
    val comment: String? = null,
    val tags: List<String> = emptyList(),
    val ttl: Int = 3600,
)
