package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Json

@JsonClass(generateAdapter = true)
data class RExecutionRequest(
    @Json(name = "code") val code: String
)
