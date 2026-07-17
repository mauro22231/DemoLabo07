package com.example.demo_sanmarcosstore_lab8.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.demo_sanmarcosstore_lab8.data.remote.NetworkConstants
import com.example.demo_sanmarcosstore_lab8.data.remote.RetrofitClient
import com.example.demo_sanmarcosstore_lab8.data.remote.model.GoogleLoginRequest
import com.example.demo_sanmarcosstore_lab8.data.remote.model.LoginRequest
import com.example.demo_sanmarcosstore_lab8.data.remote.model.RefreshTokenRequest
import com.example.demo_sanmarcosstore_lab8.data.remote.model.RegisterRequest
import com.example.demo_sanmarcosstore_lab8.data.session.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.demo_sanmarcosstore_lab8.data.remote.model.ErrorResponse
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.first
class SessionViewModel(
    private val sessionManager: SessionManager

) : ViewModel() {


    private val errorJson = Json {
        ignoreUnknownKeys = true
    }

    val isLoggedIn =
        sessionManager.isLoggedIn.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )

    val username =
        sessionManager.currentUsername.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    val isDarkMode =
        sessionManager.isDarkMode.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    val projectSlug =
        sessionManager.projectSlug.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue =
                NetworkConstants.DEFAULT_PROJECT_SLUG
        )


    fun setProjectSlug(
        projectSlug: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                sessionManager.setProjectSlug(
                    projectSlug.trim().lowercase()
                )

                onResult(true)
            } catch (_: Exception) {
                onResult(false)
            }
        }
    }


    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String) -> Unit
    ) {

        viewModelScope.launch {
            try {
                val currentProjectSlug =
                    sessionManager.projectSlug.first()

                val response =
                    RetrofitClient.apiService.login(
                        projectSlug = currentProjectSlug,
                        request = LoginRequest(
                            email = email.trim().lowercase(),
                            password = password,
                            deviceId =
                                sessionManager.getDeviceId()
                        )
                    )

                val body = response.body()

                if (response.isSuccessful && body != null) {
                    sessionManager.login(
                        username =
                            email.trim().lowercase(),
                        access = body.accessToken,
                        refresh = body.refreshToken
                    )

                    onResult(
                        true,
                        ""
                    )
                } else {
                    val rawError =
                        response.errorBody()?.string()

                    val serverMessage =
                        parseErrorMessage(rawError)

                    android.util.Log.e(
                        "LOGIN_API",
                        "HTTP ${response.code()}: $rawError"
                    )

                    onResult(
                        false,
                        serverMessage
                    )
                }

            } catch (e: Exception) {
                android.util.Log.e(
                    "LOGIN_API",
                    "Excepción: ${e.message}",
                    e
                )

                onResult(
                    false,
                    e.message
                        ?: "No se pudo conectar con el servidor."
                )
            }
        }
    }

    private fun parseErrorMessage(
        rawError: String?
    ): String {
        if (rawError.isNullOrBlank()) {
            return "El servidor no devolvió información del error."
        }

        return try {
            val errorResponse =
                errorJson.decodeFromString<ErrorResponse>(
                    rawError
                )

            errorResponse.message
                ?: errorResponse.detail
                ?: "Error desconocido del servidor."

        } catch (_: Exception) {
            rawError
        }
    }


    fun register(
        email: String,
        password: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val currentProjectSlug =
                    sessionManager.projectSlug.first()

                val response =
                    RetrofitClient.apiService.register(
                        projectSlug =
                            currentProjectSlug,
                        request = RegisterRequest(
                            email =
                                email.trim().lowercase(),
                            password = password
                        )
                    )

                val body = response.body()

                if (response.isSuccessful && body != null) {
                    android.util.Log.d(
                        "REGISTER_API",
                        "Registro exitoso. userId=${body.userId}"
                    )

                    onResult(true)
                } else {
                    val errorBody =
                        response.errorBody()?.string()
                            ?: "Sin cuerpo de error"

                    android.util.Log.e(
                        "REGISTER_API",
                        "HTTP ${response.code()}: $errorBody"
                    )

                    onResult(false)
                }

            } catch (e: Exception) {
                android.util.Log.e(
                    "REGISTER_API",
                    "Excepción: ${e.message}",
                    e
                )

                onResult(false)
            }
        }
    }

    fun loginWithGoogle(
        googleToken: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val currentProjectSlug =
                    sessionManager.projectSlug.first()

                val response =
                    RetrofitClient.apiService.loginWithGoogle(
                        projectSlug =
                            currentProjectSlug,
                        request = GoogleLoginRequest(
                            token = googleToken,
                            deviceId =
                                sessionManager.getDeviceId()
                        )
                    )

                if (
                    response.isSuccessful &&
                    response.body() != null
                ) {
                    val body = response.body()!!

                    sessionManager.login(
                        username = "Google User",
                        access = body.accessToken,
                        refresh = body.refreshToken
                    )

                    onResult(true)
                } else {
                    onResult(false)
                }

            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    fun refreshSession(
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val currentProjectSlug =
                    sessionManager.projectSlug.first()

                val currentRefresh =
                    sessionManager.refreshToken
                        .firstOrNull()

                if (currentRefresh != null) {

                    val response =
                        RetrofitClient.apiService.refreshToken(
                            projectSlug =
                                currentProjectSlug,
                            request = RefreshTokenRequest(
                                refreshToken =
                                    currentRefresh,
                                deviceId =
                                    sessionManager.getDeviceId()
                            )
                        )

                    if (
                        response.isSuccessful &&
                        response.body() != null
                    ) {
                        val body = response.body()!!

                        sessionManager.updateTokens(
                            access = body.accessToken,
                            refresh = body.refreshToken
                        )

                        onResult(true)
                        return@launch
                    }
                }

                onResult(false)

            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            sessionManager.setDarkMode(enabled)
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.logout()
        }
    }

    class Factory(
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            return SessionViewModel(
                sessionManager
            ) as T
        }
    }
}