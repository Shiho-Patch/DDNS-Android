package xyz.philei.ddnsupdater.ui.tools

/**
 * Tools is an enum class that represents the tools that can be used to manage DNS records.
 * @param displayName The display name of the tool.
 */
enum class Tools(
    val displayName: String,
) {
    DNS_RECORDS("DNS Records"),
    LOG("Log"),
    ;

    override fun toString(): String = displayName
}
