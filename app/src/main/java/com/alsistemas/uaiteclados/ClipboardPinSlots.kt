package com.alsistemas.uaiteclados

/** Bounded ordered slots; avoids JSON serialization on every pin change. */
internal object ClipboardPinSlots {
    const val LEGACY_KEY = "pins"
    private const val ESCAPE = "~uai-utf16~"
    // SharedPreferences uses XML. Escape only exceptional text (including CR,
    // controls and unpaired surrogates) so the original UTF-16 units round-trip.
    private fun encode(text: String): String {
        var i = 0
        var unsafe = text.startsWith(ESCAPE)
        while (!unsafe && i < text.length) {
            val c = text[i++]
            if (Character.isHighSurrogate(c)) {
                if (i < text.length && Character.isLowSurrogate(text[i])) i++ else unsafe = true
            } else if (Character.isLowSurrogate(c) || c == '\r' || c == '\t' ||
                (c < ' ' && c != '\n') || c == '\uFFFE' || c == '\uFFFF') unsafe = true
        }
        if (!unsafe) return text
        val bytes = ByteArray(text.length * 2)
        text.forEachIndexed { j, c -> bytes[j * 2] = (c.code ushr 8).toByte(); bytes[j * 2 + 1] = c.code.toByte() }
        return ESCAPE + java.util.Base64.getEncoder().encodeToString(bytes)
    }
    private fun decode(value: String?): String? {
        if (value == null || !value.startsWith(ESCAPE)) return value
        if (value.length > ESCAPE.length + 4 * ((ClipboardLogic.MAX_TEXT * 2 + 2) / 3)) return null
        return runCatching {
            val bytes = java.util.Base64.getDecoder().decode(value.substring(ESCAPE.length))
            require(bytes.size % 2 == 0 && bytes.size <= ClipboardLogic.MAX_TEXT * 2)
            String(CharArray(bytes.size / 2) { j -> ((bytes[j * 2].toInt() and 255) shl 8 or (bytes[j * 2 + 1].toInt() and 255)).toChar() })
        }.getOrNull()
    }
    fun key(index: Int) = "pin_v2_$index"
    fun read(value: (String) -> String?): List<String> =
        (0 until ClipboardLogic.MAX_PINNED).mapNotNull { decode(value(key(it))) }
            .filter(ClipboardLogic::acceptable).distinct()
    fun changes(before: (String) -> String?, pins: List<String>): Map<String, String?> {
        require(pins.size <= ClipboardLogic.MAX_PINNED && pins.all(ClipboardLogic::acceptable))
        val result = linkedMapOf<String, String?>()
        for (i in 0 until ClipboardLogic.MAX_PINNED) {
            val key = key(i)
            val next = pins.getOrNull(i)
            if (decode(before(key)) != next || (next == null && before(key) != null)) result[key] = next?.let(::encode)
        }
        return result
    }
}
