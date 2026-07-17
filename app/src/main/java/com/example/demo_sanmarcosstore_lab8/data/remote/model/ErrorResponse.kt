package com.example.demo_sanmarcosstore_lab8.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val message: String? = null,
    val detail: String? = null
)