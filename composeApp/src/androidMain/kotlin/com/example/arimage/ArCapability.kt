package com.example.arimage

import android.content.Context
import com.google.ar.core.ArCoreApk

actual class ArCapability(private val context: Context) {
    actual suspend fun checkSupport(): ArSupport {
        val availability = ArCoreApk.getInstance().checkAvailability(context)

        // availability can be transient; if you care, loop until not transient.
        return when {
            availability.isSupported -> ArSupport(isNativeArSupported = true)
            availability.isTransient -> ArSupport(isNativeArSupported = false, reason = "Transient error")
            else -> ArSupport(isNativeArSupported = false, reason = "Unsupported")
        }
    }
}