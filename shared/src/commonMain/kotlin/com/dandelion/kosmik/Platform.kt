package com.dandelion.kosmik

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
