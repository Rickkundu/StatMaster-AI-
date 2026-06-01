package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Json

@JsonClass(generateAdapter = true)
data class RExecutionResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "consoleOutput") val consoleOutput: String? = null,
    @Json(name = "errorOutput") val errorOutput: String? = null,
    @Json(name = "warnings") val warnings: List<String>? = null,
    @Json(name = "plots") val plots: List<String>? = null,
    @Json(name = "executionTimeMs") val executionTimeMs: Long? = null,
    @Json(name = "output") val output: String? = null,
    @Json(name = "error") val error: String? = null,
    @Json(name = "errorLine") val errorLine: String? = null,
    @Json(name = "hint") val hint: String? = null
) {
    val finalOutput: String
        get() = output ?: consoleOutput ?: ""

    val finalError: String
        get() = error ?: errorOutput ?: ""
}
