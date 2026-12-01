package com.alsistemas.uaiteclados

/** Keep the legacy universal filename so alpha.9 and alpha.10 can update. */
internal object ReleaseAssets {
    private val supported = setOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
    fun preferredNames(version: String, deviceAbis: List<String>): List<String> =
        deviceAbis.filter { it in supported }.distinct().map { "UaiTeclados-v$version-$it.apk" } +
            listOf("UaiTeclados-v$version.apk")
}
