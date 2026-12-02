package com.alsistemas.uaiteclado

import java.io.File

/** Tests exercise the exact editable files packaged into the APK, not duplicate fixtures. */
open class LexiconTestBase {
    init {
        val root = generateSequence(File(System.getProperty("user.dir")).absoluteFile) { it.parentFile }
            .flatMap { sequenceOf(File(it, "app/src/main/assets"), File(it, "src/main/assets")) }
            .firstOrNull { File(it, "lexicon/portugues-base.txt").isFile }
            ?: error("Assets lexicais não encontrados")
        check(BundledLexicons.ensure { File(root, it).reader(Charsets.UTF_8) } > 0)
    }
}
