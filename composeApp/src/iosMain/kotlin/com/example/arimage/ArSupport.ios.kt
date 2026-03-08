package com.example.arimage

import androidx.compose.runtime.Composable

@Composable
actual fun rememberArSupportStatus(): ArSupportStatus {
    return ArSupportStatus.UNSUPPORTED
}
