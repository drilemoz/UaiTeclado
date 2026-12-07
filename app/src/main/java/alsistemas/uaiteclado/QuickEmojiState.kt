package alsistemas.uaiteclado

/** Keeps the base list scoped to the current personalization policy. */
internal class QuickEmojiState {
    private var cached: List<String>? = null
    private var personalized: Boolean? = null
    fun base(personal: Boolean, load: () -> List<String>): List<String> {
        if (personalized != personal || cached == null) {
            cached = load().toList()
            personalized = personal
        }
        return requireNotNull(cached)
    }
    fun invalidate() { cached = null; personalized = null }
    companion object {
        fun merge(contextual: List<String>, base: List<String>) = (contextual + base + EmojiCatalog.defaults).distinct().filter { !EmojiCatalog.isText(it) || EmojiLayoutRules.fitsQuick(it) }.take(8)
    }
}
