package org.bb.happybirthday

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
