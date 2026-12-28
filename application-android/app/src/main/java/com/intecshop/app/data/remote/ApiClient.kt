package com.intecshop.app.data.remote

import android.content.Context
import com.intecshop.app.BuildConfig
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private lateinit var tokenStore: TokenStore

    fun service(context: Context): ApiService {
        if (!::tokenStore.isInitialized) tokenStore = TokenStore(context.applicationContext)

        val authHeader = Interceptor { chain ->
            val token = runBlocking { tokenStore.getToken() }
            val request = chain.request().newBuilder().apply {
                if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                header("Accept", "application/json")
            }.build()
            chain.proceed(request)
        }

        val unauthorizedHandler = object : Authenticator {
            override fun authenticate(route: Route?, response: Response): Request? {
                if (responseCount(response) >= 2) return null
                runBlocking { tokenStore.clear() }
                return null
            }

            private fun responseCount(response: Response): Int {
                var count = 1
                var prior = response.priorResponse
                while (prior != null) {
                    count++
                    prior = prior.priorResponse
                }
                return count
            }
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authHeader)
            .authenticator(unauthorizedHandler)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    fun imageUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val origin = BuildConfig.API_BASE_URL.removeSuffix("/api/").removeSuffix("/api")
        return "$origin/${path.trimStart('/')}"
    }
}
