package xyz.philei.ddnsupdater.ui.settings

enum class IpLookup(
    val id: Long,
    val url: String,
    val displayName: String,
) {
    IPIFYv4(1, "https://api.ipify.org", "ipify.org"),
    IPINFOv4(2, "https://ipinfo.io/ip", "ipinfo.io"),
    ORAY(3, "https://ddns.oray.com/checkip", "oray.com"),
    IPIP(4, "https://myip.ipip.net/", "ipip.net"),
}

enum class Ipv6Lookup(
    val id: Long,
    val url: String,
    val displayName: String,
) {
    IPIFYv6(2, "https://api6.ipify.org", "ipify.org"),
    IPINFOv6(4, "https://v6.ipinfo.io/ip", "ipinfo.io"),
}
