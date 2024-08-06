package xyz.philei.ddnsupdater.data.model

enum class Providers(
    val displayName: String,
) {
    DUCKDNS("Duck DNS"),
    NSUPDATE("nsupdate.info"),
    OPENDNS("OpenDNS"),
    CLOUDFLARE("Cloudflare"),
    NOIP("No-IP"),
    CUSTOM("Custom"),
}
