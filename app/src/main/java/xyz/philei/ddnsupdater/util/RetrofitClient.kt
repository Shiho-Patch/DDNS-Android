package xyz.philei.ddnsupdater.util

import android.util.Log
import okhttp3.Authenticator
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.Providers

object RetrofitClient {
    private val logging =
        HttpLoggingInterceptor { message -> Log.d("Retrofit", message) }
            .setLevel(HttpLoggingInterceptor.Level.BODY)

    // Retrofit client to get public IP
    fun create(): ApiService {
        val httpClient = OkHttpClient.Builder().addInterceptor(logging)
        val retrofit =
            Retrofit
                .Builder()
                .baseUrl("https://api.ipify.org")
                .addConverterFactory(ScalarsConverterFactory.create())
                .client(httpClient.build())
                .build()

        return retrofit.create(ApiService::class.java)
    }

    // Retrofit client to update IP
    fun create(host: HostSettings): ApiService {
        val baseUrl = "https://philei.xyz" // getBaseUrl(host)
        val httpClient = OkHttpClient.Builder().addInterceptor(logging)

        /*
         * Add authentication if required
         */
        if (host.name == Providers.NSUPDATE.toString()) {
            // basic auth domain/secret
            Log.d("RetrofitClient", "NSUPDATE")
            val authenticator =
                Authenticator { route, response ->
                    val credential =
                        Credentials.basic(
                            host.domain,
                            host.secret
                        )
                    response.request
                        .newBuilder()
                        .header("Authorization", credential)
                        .build()
                }
            httpClient.authenticator(authenticator)
        } else if (host.name == Providers.NOIP.toString()) {
            // basic auth username/secret
            Log.d("RetrofitClient", "NOIP")
            val authenticator =
                Authenticator { route, response ->
                    val credential =
                        Credentials.basic(
                            host.username ?: "",
                            host.secret
                        )
                    response.request
                        .newBuilder()
                        .header("Authorization", credential)
                        .build()
                }
            httpClient.authenticator(authenticator)
        } else if (host.name == Providers.CLOUDFLARE.toString()) {
            // Bearer token auth with API token
            Log.d("RetrofitClient", "CLOUDFLARE")
            val authenticator =
                Authenticator { _, response ->
                    val credential = "Bearer ${host.domain}" // API Token as Bearer token
                    response.request
                        .newBuilder()
                        .header("Authorization", credential)
                        .header("Content-Type", "application/json")
                        .header("X-Auth-Email", host.username ?: "") // Add X-Auth-Email header
                        .header("X-Auth-Key", host.secret) // Add X-Auth-Key header
                        .build()
                }
            httpClient.authenticator(authenticator)
        }

        val retrofit =
            Retrofit
                .Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(ScalarsConverterFactory.create())
                .client(httpClient.build())
                .build()

        return retrofit.create(ApiService::class.java)
    }

    // Retrofit client to query DNS records
    fun createDnsRecordApiService(): DnsRecordApiService {
        val httpClient =
            OkHttpClient
                .Builder()
                .addInterceptor(logging)
                .addInterceptor { chain ->
                    val originalRequest = chain.request()
                    val requestWithHeader =
                        originalRequest
                            .newBuilder()
                            .header("accept", "application/dns-json")
                            .build()
                    chain.proceed(requestWithHeader)
                }.build()
        val retrofit =
            Retrofit
                .Builder()
                .baseUrl("https://cloudflare-dns.com/") // Cloudflare DNS API endpoint
                .addConverterFactory(GsonConverterFactory.create())
                .client(httpClient)
                .build()

        return retrofit.create(DnsRecordApiService::class.java)
    }
}
