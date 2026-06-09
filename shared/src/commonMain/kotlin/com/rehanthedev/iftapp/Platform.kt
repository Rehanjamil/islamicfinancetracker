package com.rehanthedev.iftapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform