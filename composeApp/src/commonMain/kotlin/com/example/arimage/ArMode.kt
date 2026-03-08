package com.example.arimage

enum class ArMode {
    NATIVE_AR, SURFACE
}

data class ArSupport(
    val isNativeArSupported: Boolean,
    val reason: String? = null
)

expect class ArCapability {
    suspend fun checkSupport(): ArSupport
}