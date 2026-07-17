package com.example.demo_sanmarcosstore_lab8.data.remote


import com.example.demo_sanmarcosstore_lab8.data.remote.model.RegisterResponse
import com.example.demo_sanmarcosstore_lab8.data.remote.model.GoogleLoginRequest
import com.example.demo_sanmarcosstore_lab8.data.remote.model.LoginRequest
import com.example.demo_sanmarcosstore_lab8.data.remote.model.RefreshTokenRequest
import com.example.demo_sanmarcosstore_lab8.data.remote.model.RegisterRequest
import com.example.demo_sanmarcosstore_lab8.data.remote.model.TokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("{projectSlug}/auth/register")
    suspend fun register(
        @Path("projectSlug")
        projectSlug: String,

        @Body
        request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("{projectSlug}/auth/login")
    suspend fun login(
        @Path("projectSlug")
        projectSlug: String,

        @Body
        request: LoginRequest
    ): Response<TokenResponse>

    @POST("{projectSlug}/auth/google")
    suspend fun loginWithGoogle(
        @Path("projectSlug")
        projectSlug: String,

        @Body
        request: GoogleLoginRequest
    ): Response<TokenResponse>

    @POST("{projectSlug}/auth/refresh-token")
    suspend fun refreshToken(
        @Path("projectSlug")
        projectSlug: String,

        @Body
        request: RefreshTokenRequest
    ): Response<TokenResponse>


}