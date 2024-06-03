package xyz.philei.ddnsupdater.utils

import retrofit2.http.GET
import retrofit2.http.Url

interface ApiService {
    @GET
    suspend fun updateIp(
        @Url url: String,
    ): String

    @GET
    suspend fun getIp(
        @Url url: String,
    ): String

    @GET
    suspend fun getIp(): String
}
