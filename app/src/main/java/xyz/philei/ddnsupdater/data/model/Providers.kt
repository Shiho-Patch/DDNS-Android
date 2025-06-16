package xyz.philei.ddnsupdater.data.model

enum class IpUpdateCapability {
    IPV4_ONLY,
    IPV6_ONLY,
    IPV4_AND_IPV6_SEPARATE, // Requires two different URLs
    IPV4_AND_IPV6_COMBINED, // Can update both with one URL
}

enum class Providers(
    val displayName: String,
    val usernameRequired: Boolean,
    val domainRequired: Boolean,
    val secretRequired: Boolean,
    val urlRequired: Boolean,
    val domain: String = "",
    val capability: IpUpdateCapability,
) {
    DUCKDNS(
        "Duck DNS",
        false,
        true,
        true,
        false,
        "duckdns.org",
        IpUpdateCapability.IPV4_AND_IPV6_COMBINED
    ),
    NSUPDATE(
        "nsupdate.info",
        false,
        true,
        true,
        false,
        "",
        IpUpdateCapability.IPV4_AND_IPV6_SEPARATE
    ),
    OPENDNS(
        "OpenDNS",
        true,
        true,
        true,
        false,
        "",
        IpUpdateCapability.IPV4_ONLY
    ),
    NOIP(
        "No-IP",
        true,
        true,
        true,
        false,
        "",
        IpUpdateCapability.IPV4_AND_IPV6_SEPARATE
    ),
    CUSTOM(
        "Custom",
        false,
        true,
        false,
        true,
        "",
        IpUpdateCapability.IPV4_AND_IPV6_COMBINED
    ),
    HE_DNS(
        "HE-DNS",
        false,
        true,
        true,
        false,
        "",
        IpUpdateCapability.IPV4_AND_IPV6_SEPARATE
    ),
}
