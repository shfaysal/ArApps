package com.example.arimage

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.google.ar.core.ArCoreApk

@Composable
actual fun rememberArSupportStatus(): ArSupportStatus {
    val context = LocalContext.current
    var status by remember { mutableStateOf(ArSupportStatus.UNKNOWN) }

    LaunchedEffect(Unit) {
        val availability = ArCoreApk.getInstance().checkAvailability(context)
        status = if (availability.isSupported) {
            ArSupportStatus.SUPPORTED
        } else if (availability == ArCoreApk.Availability.UNKNOWN_CHECKING) {
            ArSupportStatus.UNKNOWN
        } else {
            ArSupportStatus.UNSUPPORTED
        }
    }
    return status
}
