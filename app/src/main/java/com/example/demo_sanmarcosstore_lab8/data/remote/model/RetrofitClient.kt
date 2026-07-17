package com.example.demo_sanmarcosstore_lab8.data.remote

import com.example.demo_sanmarcosstore_lab8.data.session.SessionManager
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object RetrofitClient {

    private lateinit var sessionManager: SessionManager

    fun initialize(
        sessionManager: SessionManager
    ) {
        this.sessionManager = sessionManager
    }

    private val json: Json by lazy {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    private val loggingInterceptor:
            HttpLoggingInterceptor by lazy {

        HttpLoggingInterceptor().apply {
            level =
                HttpLoggingInterceptor.Level.BODY

            /*
             * Oculta el token en Logcat.
             */
            redactHeader("Authorization")
        }
    }

    /*
     * Cliente exclusivo para renovar tokens.
     *
     * No contiene TokenAuthenticator para evitar
     * una llamada recursiva si refresh-token devuelve 401.
     */
    private val refreshOkHttpClient:
            OkHttpClient by lazy {

        OkHttpClient.Builder()
            .addInterceptor(
                loggingInterceptor
            )
            .build()
    }

    private val refreshRetrofit:
            Retrofit by lazy {

        Retrofit.Builder()
            .baseUrl(
                NetworkConstants.BASE_URL
            )
            .client(
                refreshOkHttpClient
            )
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    private val refreshApiService:
            ApiService by lazy {

        refreshRetrofit.create(
            ApiService::class.java
        )
    }

    private val authorizationInterceptor:
            AuthorizationInterceptor by lazy {

        check(
            ::sessionManager.isInitialized
        ) {
            "RetrofitClient no fue inicializado."
        }

        AuthorizationInterceptor(
            sessionManager = sessionManager
        )
    }

    private val tokenAuthenticator:
            TokenAuthenticator by lazy {

        check(
            ::sessionManager.isInitialized
        ) {
            "RetrofitClient no fue inicializado."
        }

        TokenAuthenticator(
            sessionManager = sessionManager,
            refreshApiService = refreshApiService
        )
    }

    private val okHttpClient:
            OkHttpClient by lazy {

        OkHttpClient.Builder()
            .addInterceptor(
                authorizationInterceptor
            )
            .authenticator(
                tokenAuthenticator
            )
            .addInterceptor(
                loggingInterceptor
            )
            .build()
    }

    private val retrofit:
            Retrofit by lazy {

        Retrofit.Builder()
            .baseUrl(
                NetworkConstants.BASE_URL
            )
            .client(
                okHttpClient
            )
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(
            ApiService::class.java
        )
    }
}