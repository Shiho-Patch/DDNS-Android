package xyz.philei.ddnsupdater.data.model

enum class Providers(
    val displayName: String,
    val usernameRequired: Boolean,
    val domainRequired: Boolean,
    val secretRequired: Boolean,
    val urlRequired: Boolean,
    val zoneIdRequired: Boolean = false,
) {
    DUCKDNS("Duck DNS", false, true, true, false),
    NSUPDATE("nsupdate.info", false, true, true, false),
    OPENDNS("OpenDNS", false, true, true, false),
    CLOUDFLARE("Cloudflare", true, true, true, true, true),
    NOIP("No-IP", true, true, true, false),
    CUSTOM("Custom", false, true, false, true),
}
