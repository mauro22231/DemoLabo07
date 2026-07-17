package com.example.demo_sanmarcosstore_lab8.data.remote

import android.util.Log
import com.example.demo_sanmarcosstore_lab8.data.remote.model.RefreshTokenRequest
import com.example.demo_sanmarcosstore_lab8.data.session.SessionManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import kotlinx.coroutines.flow.first
class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshApiService: ApiService
) : Authenticator {

    private val refreshLock = Any()

    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {
        return synchronized(refreshLock) {

            /*
             * Evita que OkHttp intente renovar el token
             * indefinidamente.
             */
            if (responseCount(response) >= 2) {
                Log.e(
                    "TOKEN_AUTH",
                    "Se alcanzó el límite de reintentos."
                )
                return@synchronized null
            }

            val path = response.request.url.encodedPath

            /*
             * Nunca se debe ejecutar el refresh automático
             * sobre los propios endpoints de autenticación.
             */
            val isAuthenticationRequest =
                path.endsWith("/auth/register") ||
                        path.endsWith("/auth/login") ||
                        path.endsWith("/auth/google") ||
                        path.endsWith("/auth/refresh-token")

            if (isAuthenticationRequest) {
                return@synchronized null
            }

            val requestToken =
                response.request
                    .header("Authorization")
                    ?.removePrefix("Bearer ")
                    ?.trim()

            val currentAccessToken = runBlocking {
                sessionManager.accessToken.firstOrNull()
            }

            /*
             * Otra petición pudo haber renovado el token
             * mientras esta petición esperaba.
             */
            if (
                !currentAccessToken.isNullOrBlank() &&
                !requestToken.isNullOrBlank() &&
                currentAccessToken != requestToken
            ) {
                return@synchronized createRequestWithToken(
                    originalRequest = response.request,
                    accessToken = currentAccessToken
                )
            }

            val currentRefreshToken = runBlocking {
                sessionManager.refreshToken.firstOrNull()
            }

            if (currentRefreshToken.isNullOrBlank()) {
                Log.e(
                    "TOKEN_AUTH",
                    "No existe refresh token."
                )

                return@synchronized null
            }

            Log.d(
                "TOKEN_AUTH",
                "Respuesta 401 recibida. Renovando token..."
            )

            try {

                val currentProjectSlug =
                    runBlocking {
                        sessionManager.projectSlug.first()
                    }

                val refreshResponse =
                    runBlocking {
                        refreshApiService.refreshToken(
                            projectSlug =
                                currentProjectSlug,
                            request = RefreshTokenRequest(
                                refreshToken =
                                    currentRefreshToken,
                                deviceId =
                                    sessionManager.getDeviceId()
                            )
                        )
                    }

                val tokenBody = refreshResponse.body()

                if (
                    refreshResponse.isSuccessful &&
                    tokenBody != null
                ) {
                    runBlocking {
                        sessionManager.updateTokens(
                            access = tokenBody.accessToken,
                            refresh = tokenBody.refreshToken
                        )
                    }

                    Log.d(
                        "TOKEN_AUTH",
                        "Token renovado correctamente."
                    )

                    return@synchronized createRequestWithToken(
                        originalRequest = response.request,
                        accessToken = tokenBody.accessToken
                    )
                }

                Log.e(
                    "TOKEN_AUTH",
                    "No se pudo renovar el token. " +
                            "HTTP ${refreshResponse.code()}"
                )

                /*
                 * Si el refresh token también fue rechazado,
                 * la sesión ya no es válida.
                 */
                if (
                    refreshResponse.code() == 401 ||
                    refreshResponse.code() == 403
                ) {
                    runBlocking {
                        sessionManager.logout()
                    }
                }

                null

            } catch (e: Exception) {
                Log.e(
                    "TOKEN_AUTH",
                    "Error al renovar el token: ${e.message}",
                    e
                )

                null
            }
        }
    }

    private fun createRequestWithToken(
        originalRequest: Request,
        accessToken: String
    ): Request {
        return originalRequest
            .newBuilder()
            .header(
                "Authorization",
                "Bearer $accessToken"
            )
            .build()
    }

    private fun responseCount(
        response: Response
    ): Int {
        var count = 1
        var previousResponse =
            response.priorResponse

        while (previousResponse != null) {
            count++
            previousResponse =
                previousResponse.priorResponse
        }

        return count
    }
}