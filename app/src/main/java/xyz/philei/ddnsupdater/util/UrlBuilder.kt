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
            url = provider.url ?: ""
        }
    }
    return url
}

/*
fun getBaseUrl(provider: HostSettings): String {
    var baseUrl = ""

    if (provider.name == Providers.DUCKDNS.toString()) {
        baseUrl = "https://duckdns.org/"
    } else if (provider.name == Providers.NSUPDATE.toString()) {
        baseUrl = "https://${provider.domain}:${provider.secret}@ipv4.nsupdate.info"
    } else if (provider.name == Providers.NOIP.toString()) {
        baseUrl = "https://${provider.username}:${provider.secret}@dynupdate.no-ip.com"
    }
    return baseUrl
}
 */
