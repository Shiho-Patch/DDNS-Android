package xyz.philei.ddnsupdater.utils

fun buildUrl(provider: String, token: String, host: String): String {
    var url=""
    if (provider == "duckdns") {
        url = "update?domains=$host&token=$token&verbose=true&ip="
       //url = "update/${host}/${token}"
    }
    return url

}