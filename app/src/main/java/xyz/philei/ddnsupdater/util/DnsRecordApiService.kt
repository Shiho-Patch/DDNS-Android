package xyz.philei.ddnsupdater.util

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface DnsRecordApiService {
    @GET("/dns-query")
    suspend fun getDnsRecords(
        @Query("name") hostname: String,
        @Query("type") type: String = "A",
    ): DnsResponse
}

data class DnsResponse(
    @SerializedName("Status") val status: Int,
    @SerializedName("Answer") val answer: List<DnsRecordJson>,
)

data class DnsRecordJson(
    @SerializedName("host_id") val hostId: Long,
    @SerializedName("type") val type: Int,
    @SerializedName("data") val record: String, // Assuming 'data' field in JSON maps to 'record'
    @SerializedName("TTL") val ttl: Int,
)
