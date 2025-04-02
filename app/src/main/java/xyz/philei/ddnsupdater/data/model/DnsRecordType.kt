package xyz.philei.ddnsupdater.data.model

enum class DnsRecordType(
    val code: Int,
    val displayName: String,
) {
    A(1, displayName = "A"),
    AAAA(28, displayName = "AAAA"),
    TXT(16, displayName = "TXT"),
}
