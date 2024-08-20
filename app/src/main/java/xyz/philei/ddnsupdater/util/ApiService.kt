package xyz.philei.ddnsupdater.util

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Url
import xyz.philei.ddnsupdater.data.model.CloudflareDnsRecord

interface ApiService {
    @GET
    suspend fun updateIp(
        @Url url: String,
    ): String

    @GET
    suspend fun getIp(
        @Url url: String,
    ): String

    @PUT
    suspend fun updateIpCloudflare(
        @Url url: String,
        @Body dnsRecord: CloudflareDnsRecord,
    ): String
}
