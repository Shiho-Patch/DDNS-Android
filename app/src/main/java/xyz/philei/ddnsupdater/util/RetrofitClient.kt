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
        when (host.name) {
            Providers.NSUPDATE.toString() -> {
                // basic auth domain/secret
                Log.d("RetrofitClient", "NSUPDATE")
                val authenticator =
                    Authenticator { _, response ->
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
            }
            Providers.NOIP.toString() -> {
                // basic auth username/secret
                Log.d("RetrofitClient", "NOIP")
                val authenticator =
                    Authenticator { _, response ->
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
            }
            Providers.OPENDNS.toString() -> {
                // basic auth username/secret
                Log.d("RetrofitClient", "OPENDNS")
                val credential = Credentials.basic(host.username ?: "", host.secret)
                httpClient.addInterceptor { chain ->
                    val original = chain.request()
                    val requestBuilder =
                        original
                            .newBuilder()
                            .header("Authorization", credential)
                    val request = requestBuilder.build()
                    chain.proceed(request)
                }
            }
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
                .baseUrl("https://cloudflare-dns.com/") // Cloudflare DNS API endpoint will be overridden by preferences
                .addConverterFactory(GsonConverterFactory.create())
                .client(httpClient)
                .build()

        return retrofit.create(DnsRecordApiService::class.java)
    }
}
