package com.alsistemas.uaiteclado

import com.alsistemas.core.ReleaseVersion
import org.junit.Assert.*
import org.junit.Test

class ReleaseVersionTest : LexiconTestBase() {
    @Test fun orderingAndDowngrade() {
        val versions = listOf("0.1.0-alpha.51", "0.1.0-alpha.999999", "0.1.0-beta.1", "0.1.0-beta.9", "0.1.0-beta.10", "0.1.0-beta.999999", "0.1.0", "0.1.1-alpha.1")
        for (i in versions.indices) for (j in versions.indices) {
            assertEquals(i > j, ReleaseVersion.isNewer(versions[i], versions[j]))
            assertEquals(i > j, KeyboardLogic.isNewer("v" + versions[i], versions[j]))
        }
    }
    @Test fun malformedAndOutOfRangeVersionsFailClosed() {
        for (v in listOf("0.1.0-beta", "0.1.0-beta.-1", "0.1.0-rc.1", "0.1.0-beta.1000000", "10000.1.0", "v0.1.0-beta.1", "0.1.0-beta.1/../x", "0.1.0-beta.1\n")) {
            assertFalse(v, ReleaseVersion.valid(v))
            assertFalse(v, ReleaseVersion.isNewer(v,"0.1.0-alpha.51"))
        }
        assertTrue(ReleaseVersion.valid("9999.9999.9999-beta.999999"))
        assertTrue(ReleaseVersion.isNewer("9999.9999.9999", "9999.9999.9999-beta.999999"))
    }
    @Test fun betaAssetNamesPreserveFiveVariants() {
        val version = "0.1.0-beta.1"
        val names = ReleaseAssets.preferredNames(version,listOf("arm64-v8a","armeabi-v7a","x86_64","x86"))
        assertEquals(listOf("UaiTeclado-v$version-arm64-v8a.apk","UaiTeclado-v$version-armeabi-v7a.apk","UaiTeclado-v$version-x86_64.apk","UaiTeclado-v$version-x86.apk","UaiTeclado-v$version.apk"),names)
    }
}
