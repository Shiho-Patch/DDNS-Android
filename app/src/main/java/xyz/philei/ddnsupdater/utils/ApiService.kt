package xyz.philei.ddnsupdater.utils

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url

private val logging = HttpLoggingInterceptor { message -> Log.d("Retrofit", message) }
    .setLevel(HttpLoggingInterceptor.Level.BODY)

private val httpClient = OkHttpClient.Builder().addInterceptor(logging)


private val retrofit = Retrofit.Builder()
    .baseUrl("https://www.duckdns.org/")
    .addConverterFactory(ScalarsConverterFactory.create())
    .client(httpClient.build())
    .build()

val updateService = retrofit.create(ApiService::class.java)

interface ApiService {
    @GET
    suspend fun updateIp(@Url url: String): String
}
