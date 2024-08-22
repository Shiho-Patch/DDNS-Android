package xyz.philei.ddnsupdater.util

import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.Providers

fun buildUrl(provider: HostSettings): String {
    var url = ""

    when (provider.name) {
        Providers.DUCKDNS.toString() -> {
            url = "https://duckdns.org/update?domains=${provider.domain}&token=${provider.secret}&verbose=true&ip="
        }
        Providers.NSUPDATE.toString() -> {
            url = "https://${provider.domain}:${provider.secret}@ipv4.nsupdate.info/nic/update"
        }
        Providers.NOIP.toString() -> {
            url = "https://${provider.username}:${provider.secret}@dynupdate.no-ip.com/nic/update?hostname=${provider.domain}"
        }
        Providers.CUSTOM.toString() -> {
            url = provider.url ?: ""
        }
        Providers.CLOUDFLARE.toString() -> {
            url = "https://api.cloudflare.com/client/v4/zones/${provider.zoneId}/dns_records?name=${provider.domain}&type=A"
        }
    }
    return url
}
