package com.alsistemas.uaiteclado

/** Singular release filenames for the new Android identity, with a universal fallback. */
internal object ReleaseAssets {
    private val supported = setOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
    fun preferredNames(version: String, deviceAbis: List<String>): List<String> =
        deviceAbis.filter { it in supported }.distinct().map { "UaiTeclado-v$version-$it.apk" } +
            listOf("UaiTeclado-v$version.apk")
}
