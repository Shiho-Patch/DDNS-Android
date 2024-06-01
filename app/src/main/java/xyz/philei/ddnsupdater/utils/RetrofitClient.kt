package xyz.philei.ddnsupdater.utils

import android.util.Log
import okhttp3.Authenticator
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import xyz.philei.ddnsupdater.data.model.HostSettings

object RetrofitClient {
    val logging =
        HttpLoggingInterceptor { message -> Log.d("Retrofit", message) }
            .setLevel(HttpLoggingInterceptor.Level.BODY)

    fun create(provider: HostSettings): ApiService {
        val baseUrl = getBaseUrl(provider)
        val httpClient = OkHttpClient.Builder().addInterceptor(logging)

        /*
         * Add authentication if required
         */
        if (provider.name == "nsupdate") {
            val authenticator =
                Authenticator { route, response ->
                    val credential =
                        Credentials.basic(
                            provider.domain,
                            provider.secret
                        )
                    response.request.newBuilder()
                        .header("Authorization", credential)
                        .build()
                }
            httpClient.authenticator(authenticator)
        }

        val retrofit =
            Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(ScalarsConverterFactory.create())
                .client(httpClient.build())
                .build()

        return retrofit.create(ApiService::class.java)
    }
}
