package com.example.arimage

import platform.ARKit.ARWorldTrackingConfiguration

actual class ArCapability {

    actual suspend fun checkSupport(): ArSupport {
        val ok = ARWorldTrackingConfiguration.isSupported()
        return if (ok) ArSupport(true) else ArSupport(false, "ARKit world tracking not supported")
    }
}