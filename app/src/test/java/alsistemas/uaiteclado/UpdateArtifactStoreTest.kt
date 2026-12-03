package alsistemas.uaiteclado

import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import org.junit.Assert.*
import org.junit.Test

class UpdateArtifactStoreTest {
    private fun withStore(block: (UpdateArtifactStore) -> Unit) {
        val dir = Files.createTempDirectory("update-test").toFile()
        try { block(UpdateArtifactStore(dir)) } finally { dir.deleteRecursively() }
    }
    @Test fun fullDownloadAndResume() = withStore { s ->
        val seen = mutableListOf<Long>()
        s.copy(ByteArrayInputStream(byteArrayOf(1,2)), 0, 4, {true}, {seen.add(it)})
        s.copy(ByteArrayInputStream(byteArrayOf(3,4)), 2, 4, {true}, {seen.add(it)})
        assertTrue(s.partial.readBytes().contentEquals(byteArrayOf(1,2,3,4)))
        assertEquals(listOf(2L,4L), seen)
    }
    @Test fun pauseBeforeOpeningPreservesPartial() = withStore { s ->
        s.partial.writeText("old")
        s.copy(ByteArrayInputStream(byteArrayOf(9)),0,4,{false},{error("progress")})
        assertEquals("old",s.partial.readText())
    }
    @Test fun pauseDuringFirstReadPreservesPartial() = withStore { s ->
        s.partial.writeText("old")
        var running = true
        val input = object : InputStream() {
            override fun read(): Int = error("unexpected")
            override fun read(b: ByteArray, off: Int, len: Int): Int { running=false; b[off]=9; return 1 }
        }
        s.copy(input,0,4,{running},{error("progress")})
        assertEquals("old",s.partial.readText())
    }
    @Test fun firstReadFailurePreservesPartial() = withStore { s ->
        s.partial.writeText("old")
        val input = object : InputStream() { override fun read(): Int = throw IOException("offline") }
        assertTrue(runCatching { s.copy(input,0,4,{true},{}) }.isFailure)
        assertEquals("old",s.partial.readText())
    }
    @Test fun rejectsOversizeAndWrongOffset() = withStore { s ->
        s.partial.writeText("ab")
        assertTrue(runCatching { s.copy(ByteArrayInputStream(byteArrayOf(1,2,3)),2,4,{true},{}) }.isFailure)
        assertEquals("ab",s.partial.readText())
        assertTrue(runCatching { s.copy(ByteArrayInputStream(byteArrayOf(1)),1,4,{true},{}) }.isFailure)
        assertEquals("ab",s.partial.readText())
    }
    @Test fun restartReplacesPartialWhenDataArrives() = withStore { s ->
        s.partial.writeText("old")
        s.copy(ByteArrayInputStream("new!".toByteArray()),0,4,{true},{})
        assertEquals("new!",s.partial.readText())
    }
    @Test fun hashChecksContentAndSize() = withStore { s ->
        s.partial.writeText("abc")
        val digest = "sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
        s.verifyHash(s.partial,3,digest)
        assertTrue(runCatching { s.verifyHash(s.partial,4,digest) }.isFailure)
        s.partial.writeText("abd")
        assertTrue(runCatching { s.verifyHash(s.partial,3,digest) }.isFailure)
    }
    @Test fun cleanupAttemptsBothAndReportsFailure() = withStore { s ->
        s.partial.mkdirs(); File(s.partial,"blocked").writeText("x")
        s.apk.writeText("apk")
        assertTrue(!s.clear()); assertTrue(!s.apk.exists())
        s.partial.deleteRecursively(); assertTrue(s.clear())
    }
    @Test fun removesInvalidSizes() = withStore { s ->
        s.partial.writeText("12345"); s.apk.writeText("12")
        s.prepare(4)
        assertTrue(!s.partial.exists()); assertTrue(!s.apk.exists())
        assertEquals(0L,s.bytes(4))
    }
    @Test fun strictResponseHeaders() {
        TransferRules.validateHeaders(null,null,4)
        TransferRules.validateHeaders("4","identity",4)
        for (length in listOf("3","5","bad","-4")) assertTrue(runCatching { TransferRules.validateHeaders(length,null,4) }.isFailure)
        assertTrue(runCatching { TransferRules.validateHeaders("4","gzip",4) }.isFailure)
    }
}
