package alsistemas.uaiteclado


internal object WordForms {
    val locale = java.util.Locale.ROOT
    private val marks = Regex("\\p{M}+")
    fun fold(text: String): String {
        // ASCII has no combining marks or decompositions. Avoid normalization and
        // regex allocation on ordinary prefixes; retain the full Unicode path.
        if (text.all { it.code < 128 }) return text.lowercase(locale)
        return java.text.Normalizer.normalize(
            text.lowercase(locale), java.text.Normalizer.Form.NFD
        ).replace(marks, "")
    }

    fun canonical(text: String): String = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFC)
    // The unaccented positions remain flexible; explicit accents constrain completions.
    fun preservesTypedAccents(word: String, typed: String, foldedTyped: String): Boolean {
        if (typed == foldedTyped) return true
        if (typed.length != foldedTyped.length || word.length < typed.length) return false
        return typed.indices.all { i -> typed[i] == foldedTyped[i] || word[i] == typed[i] }
    }
    fun allUppercase(text: String): Boolean {
        var letters = 0
        for (c in text) if (c.isLetter()) {
            if (!c.isUpperCase()) return false
            letters++
        }
        return letters > 1
    }
}
