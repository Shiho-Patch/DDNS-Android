package xyz.philei.ddnsupdater.util

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface DnsRecordApiService {
    @GET
    suspend fun getDnsRecords(
        @Url url: String,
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
    @SerializedName("data") val record: String,
    @SerializedName("TTL") val ttl: Int,
)
