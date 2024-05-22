package xyz.philei.ddnsupdater.utils

import android.util.Log
import okhttp3.Authenticator
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url

data class ApiServiceArgs(
    val baseUrl: String,
    val username: String,
    val password: String
)

val logging = HttpLoggingInterceptor { message -> Log.d("Retrofit", message) }
    .setLevel(HttpLoggingInterceptor.Level.BODY)

val authenticator = Authenticator { route, response ->
    val credential = Credentials.basic("xyzphileiddnsupdater.nsupdate.info",
        "rVMK3ZfNUe")
    response.request.newBuilder()
        .header("Authorization", credential)
        .build()
}

val httpClient = OkHttpClient.Builder().addInterceptor(logging).authenticator(authenticator)

val retrofit = Retrofit.Builder()
    .baseUrl("https://www.duckdns.org/")
    .addConverterFactory(ScalarsConverterFactory.create())
    .client(httpClient.build())
    .build()

val updateService = retrofit.create(ApiService::class.java)

interface ApiService {
    @GET
    suspend fun updateIp(@Url url: String): String
}
