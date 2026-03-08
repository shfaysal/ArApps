package com.example.arimage

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun ArSurface(
    modifier: Modifier,
    selectedAssetKey: String,
    resetSignal: Int,
    removeLastSignal: Int,
    takePhotoSignal: Int
)