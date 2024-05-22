package xyz.philei.ddnsupdater.utils

import xyz.philei.ddnsupdater.data.model.ProviderSettings


fun buildUrl(provider: ProviderSettings): String {
    var url=""

    if (provider.name == "duckdns") {
        url = "https://duckdns.org/update?domains=${provider.domain}&token=${provider.secret}&verbose=true&ip="
    } else if (provider.name == "nsupdate") {
        url = "https://${provider.domain}:${provider.secret}@ipv4.nsupdate.info/nic/update"
    }
    return url
}