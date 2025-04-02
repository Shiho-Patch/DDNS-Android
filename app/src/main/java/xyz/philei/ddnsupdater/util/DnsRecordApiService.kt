package xyz.philei.ddnsupdater.util

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface DnsRecordApiService {
    @GET("/dns-query")
    suspend fun getDnsRecords(
        @Query("name") hostname: String,
        @Query("type") type: List<String>,
    ): DnsResponse
}

data class DnsResponse(
    @SerializedName("Status") val status: Int,
    @SerializedName("TC") val tc: Boolean,
    @SerializedName("RD") val rd: Boolean,
    @SerializedName("RA") val ra: Boolean,
    @SerializedName("AD") val ad: Boolean,
    @SerializedName("CD") val cd: Boolean,
    @SerializedName("Question") val question: List<Question>?,
    @SerializedName("Answer") val answer: List<DnsRecordJson>?,
    @SerializedName("Comment") val comment: List<String>?,
)

data class Question(
    @SerializedName("name") val name: String,
    @SerializedName("type") val type: Int,
)

data class DnsRecordJson(
    @SerializedName("host_id") val hostId: Long,
    @SerializedName("type") val type: Int,
    @SerializedName("data") val record: String,
    @SerializedName("TTL") val ttl: Int,
)
