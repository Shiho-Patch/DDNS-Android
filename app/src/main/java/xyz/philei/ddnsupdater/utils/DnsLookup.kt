package xyz.philei.ddnsupdater.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.UnknownHostException

suspend fun resolveIpAddress(hostname: String): List<String> {
    return withContext(Dispatchers.IO) {
        val ipAddresses = mutableListOf<String>()
        try {
            val ipAddress = InetAddress.getByName(hostname)
            ipAddresses.add(ipAddress.hostAddress!!)
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        }
        ipAddresses
    }
}
