package com.example.arimage

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform