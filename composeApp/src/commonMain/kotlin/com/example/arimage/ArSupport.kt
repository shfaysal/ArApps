package com.example.arimage

import androidx.compose.runtime.Composable

enum class ArSupportStatus {
    SUPPORTED,
    UNSUPPORTED,
    UNKNOWN
}

@Composable
expect fun rememberArSupportStatus(): ArSupportStatus
