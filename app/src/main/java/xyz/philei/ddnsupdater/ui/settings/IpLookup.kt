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
    IDENTME(5, "https://4.ident.me/", "ident.me"),
}

enum class Ipv6Lookup(
    val id: Long,
    val url: String,
    val displayName: String,
) {
    IPIFYv6(1, "https://api6.ipify.org", "ipify.org"),
    IPINFOv6(2, "https://v6.ipinfo.io/ip", "ipinfo.io"),
    IDENTME(3, "https://6.ident.me/", "ident.me"),
}

enum class DnsLookup(
    val id: Long,
    val url: String,
    val displayName: String,
) {
    CLOUDFLARE(1, "https://cloudflare-dns.com/dns-query", "Cloudflare"),
    GOOGLE(2, "https://dns.google/resolve", "Google"),
    DNSPOD(3, "https://doh.pub/dns-query", "DNSPod (Tencent)"),
    NEXTDNS(4, "https://dns.nextdns.io/dns-query", "NextDNS"),
}
