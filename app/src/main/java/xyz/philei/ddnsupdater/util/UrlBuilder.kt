package xyz.philei.ddnsupdater.util

import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.Providers

fun buildUrl(provider: HostSettings): String {
    var url = ""

    if (provider.name == Providers.DUCKDNS.toString()) {
        url = "https://duckdns.org/update?domains=${provider.domain}&token=${provider.secret}&verbose=true&ip="
    } else if (provider.name == Providers.NSUPDATE.toString()) {
        url = "https://${provider.domain}:${provider.secret}@ipv4.nsupdate.info/nic/update"
    }
    return url
}

fun getBaseUrl(provider: HostSettings): String {
    var baseUrl = ""

    if (provider.name == Providers.DUCKDNS.toString()) {
        baseUrl = "https://duckdns.org/"
    } else if (provider.name == Providers.NSUPDATE.toString()) {
        baseUrl = "https://${provider.domain}:${provider.secret}@ipv4.nsupdate.info"
    }
    return baseUrl
}
