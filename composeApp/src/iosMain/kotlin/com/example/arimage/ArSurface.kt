package com.example.arimage

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIView

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun ArSurface(
    modifier: Modifier,
    selectedAssetKey: String,
    resetSignal: Int,
    removeLastSignal: Int,
    takePhotoSignal: Int
) {
    UIKitView(
        modifier = modifier,
        factory = { UIView() },  // placeholder; replace with your AR container view
        update = { _ -> }
    )
}