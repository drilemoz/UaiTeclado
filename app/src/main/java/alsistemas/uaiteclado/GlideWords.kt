package alsistemas.uaiteclado

/** Conservative local decoder: exact signatures first, then a unique candidate with one extra interior key. */
internal object GlideWords {
    const val PREF = "glide_typing"
    fun signature(text: String): String = buildString {
        for (c in WordForms.fold(text)) if (lastOrNull() != c) append(c)
    }
    internal class Index(words: List<String>) {
        private val entries = words.filter { it.length in 3..32 && it.all(Char::isLetter) }
            .groupBy(::signature).mapValues { (_, values) -> values.distinct() }
        fun decode(path: String): String? {
            if (path.length !in 3..32 || path.any { it !in 'a'..'z' }) return null
            entries[path]?.let { return it.first() }
            // Only tolerate one incidental interior key. Keep endpoints, reject
            // short paths and ambiguous matches (including spelling collisions).
            if (path.length < 5) return null
            var match: String? = null
            for (i in 1 until path.lastIndex) {
                val candidate = path.removeRange(i, i + 1)
                // Removing an intermediate key can join two identical letters.
                val folded = signature(candidate)
                if (folded.length < 4) continue
                val values = entries[folded] ?: continue
                if (values.size != 1) return null
                val word = values.single()
                if (match != null && match != word) return null
                match = word
            }
            return match
        }
    }
    @Volatile private var index = Index(emptyList())
    fun install(value: Index) { index = value }
    fun decode(path: String) = index.decode(path)
    fun insertion(word: String, before: String, after: String): String =
        (if (before.lastOrNull()?.isLetterOrDigit() == true) " " else "") + word +
            (if (after.firstOrNull()?.let { it.isWhitespace() || it in ",.;:!?)]}" } == true) "" else " ")
}

/** Consecutive visits to the same key count only once. */
internal class GlideTrace {
    private val path = StringBuilder()
    private var overflow = false
    fun visit(key: Char?) {
        if (key == null || path.lastOrNull() == key || overflow) return
        if (path.length == 32) { overflow = true; return }
        path.append(key)
    }
    fun decode(): String? = if (overflow) null else GlideWords.decode(path.toString())
    val moved get() = path.length > 1
}
