package xyz.philei.ddnsupdater.ui.tools

enum class Tools(
    val displayName: String,
) {
    DNS_RECORDS("DNS Records"),
    LOG("Log"),
    ;

    override fun toString(): String = displayName
}
