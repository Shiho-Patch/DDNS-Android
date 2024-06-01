package xyz.philei.ddnsupdater.utils

import xyz.philei.ddnsupdater.data.model.HostSettings

fun buildUrl(provider: HostSettings): String {
    var url = ""

    if (provider.name == "duckdns") {
        url = "https://duckdns.org/update?domains=${provider.domain}&token=${provider.secret}&verbose=true&ip="
    } else if (provider.name == "nsupdate") {
        url = "https://${provider.domain}:${provider.secret}@ipv4.nsupdate.info/nic/update"
    }
    return url
}

fun getBaseUrl(provider: HostSettings): String {
    var baseUrl = ""

    if (provider.name == "duckdns") {
        baseUrl = "https://duckdns.org/"
    } else if (provider.name == "nsupdate") {
        baseUrl = "https://${provider.domain}:${provider.secret}@ipv4.nsupdate.info"
    }
    return baseUrl
}
