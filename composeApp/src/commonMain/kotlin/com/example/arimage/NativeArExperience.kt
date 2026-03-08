package com.example.arimage

interface NativeArExperience {

    suspend fun start()
    suspend fun stop()
}

interface SurfaceArExperience {
    suspend fun start()
    suspend fun stop()
}