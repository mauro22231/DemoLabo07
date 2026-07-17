package com.example.demo_sanmarcosstore_lab8.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterResponse(
    @SerialName("user_id")
    val userId: String
)