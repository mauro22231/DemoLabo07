package com.example.demo_sanmarcosstore_lab8.data.remote

import com.example.demo_sanmarcosstore_lab8.data.session.SessionManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthorizationInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        /*
         * Los endpoints de autenticación no necesitan
         * el access token.
         */
        val isAuthenticationRequest =
            path.endsWith("/auth/register") ||
                    path.endsWith("/auth/login") ||
                    path.endsWith("/auth/google") ||
                    path.endsWith("/auth/refresh-token")

        if (isAuthenticationRequest) {
            return chain.proceed(originalRequest)
        }

        val accessToken = runBlocking {
            sessionManager.accessToken.firstOrNull()
        }

        if (accessToken.isNullOrBlank()) {
            return chain.proceed(originalRequest)
        }

        val authenticatedRequest =
            originalRequest.newBuilder()
                .header(
                    "Authorization",
                    "Bearer $accessToken"
                )
                .build()

        return chain.proceed(authenticatedRequest)
    }
}