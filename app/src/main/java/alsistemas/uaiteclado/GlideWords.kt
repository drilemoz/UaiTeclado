package alsistemas.uaiteclado

/** Conservative local decoder: only exact ordered key signatures, no fuzzy guessing. */
internal object GlideWords {
    const val PREF = "glide_typing"
    fun signature(text: String): String = buildString {
        for (c in WordForms.fold(text)) if (lastOrNull() != c) append(c)
    }
    internal class Index(words: List<String>) {
        private val entries = words.filter { it.length in 3..32 && it.all(Char::isLetter) }
            .groupBy(::signature).mapValues { (_, values) -> values.distinct().first() }
        fun decode(path: String): String? = path.takeIf { it.length in 3..32 }?.let(entries::get)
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
