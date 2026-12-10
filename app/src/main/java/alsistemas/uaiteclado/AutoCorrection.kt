package alsistemas.uaiteclado

import java.text.Normalizer
import java.util.Locale

/** Conservative word-boundary policy; never applies a prefix completion as a correction. */
object AutoCorrection {
    data class Options(val enabled: Boolean = true, val accents: Boolean = true,
        val spelling: Boolean = true, val level: String = "balanced",
        val protectedWord: (String) -> Boolean = { false },
        val learnedWord: (String) -> String? = { null },
        val touchWord: ((String) -> String?)? = null,
        val automaticProse: Boolean = false)
    data class Change(val original: String, val replacement: String, val left: String, val right: String, val contextual: Boolean = false) {
        fun undo(separator: String) = Undo(original, left + replacement + separator, right, replacement.length + separator.length, contextual)
    }
    data class Undo(val original: String, val expectedBefore: String, val expectedAfter: String, val deleteLength: Int, val contextual: Boolean = false) {
        fun matches(before: String?, after: String?, selected: Boolean): Boolean =
            !selected && before != null && after != null && before.endsWith(expectedBefore) && after == expectedAfter
        // The guard is not removed. It helps detect unexpected cursor/editor changes.
    }
    private val plainWord = Regex("[\\p{L}\\p{M}]{1,32}")
    private val accents get() = CorrectionLexicon.accents
    private val typos get() = CorrectionLexicon.typos
    private val abbreviations get() = CorrectionLexicon.abbreviations
    // Common valid alternatives: no dictionary-only accent conversion for these forms.
    internal val ambiguous = setOf("ate", "agua", "experiencia", "vo", "e", "esta", "estas", "este", "tem", "vem", "por", "pode", "for", "forma", "sabia", "sabias", "secretaria", "secretarias", "pais", "avo", "avos", "publico", "publica", "numero", "numeros", "medico", "medica", "pratica", "pratico", "critica", "critico", "fabrica", "fabricas", "duvida", "duvidas", "musica", "musicas", "noticia", "noticias", "copia", "copias", "historico", "memoria", "inicio", "apoio", "apoia", "fluido", "gratuito", "ruim", "sai", "saia", "nunca", "pelo", "pela", "nos", "as", "a", "o", "se", "que", "como", "la", "da", "de", "do", "dos", "das")
    // Resolve only a few unambiguous local phrase patterns; do not rewrite entire sentences.
    private val modalCues = setOf("poderia", "pode", "podemos", "deve", "deveria", "precisa", "preciso", "vamos")
    private val infinitiveCues = setOf("atuar", "revisar", "verificar", "analisar", "trabalhar")
    private fun hasInfinitiveContext(left: String, truncated: Boolean): Boolean {
        val words = CorrectionContext.words(left, truncated).takeLast(3)
        return words.size == 3 && words[0] in modalCues && words[1] in infinitiveCues && words[2] == "e"
    }
    fun isBoundary(text: String) = text.length == 1 && text[0] in " \n\t,.;:!?…"
    private fun cased(word: String, raw: String): String? {
        val letters = raw.filter(Char::isLetter)
        return when {
            letters.all { it.isUpperCase() } -> word.uppercase(Locale.ROOT)
            letters.all { it.isLowerCase() } -> word
            letters.firstOrNull()?.isUpperCase() == true && letters.drop(1).all { it.isLowerCase() } -> word.replaceFirstChar(Char::uppercaseChar)
            else -> null // identifiers and mixed case
        }
    }
    fun decide(before: String, after: String, options: Options, ready: List<String> = emptyList(), requestedLength: Int = 96, separator: String = ""): Change? {
        if (!options.enabled || !EditorTextRules.safeSuggestionRight(after)) return null
        val token = KeyboardLogic.editablePrefix(before, requestedLength) ?: return null
        if (!plainWord.matches(token) || options.protectedWord(token)) return null
        val left = before.dropLast(token.length)
        // Never change a fragment of a URL, path, hashtag, identifier or number.
        if (!EditorTextRules.safePrefixLeft(left)) return null
        val raw = Normalizer.normalize(token.lowercase(Locale.ROOT), Normalizer.Form.NFC)
        AutomaticProse.decide(before, after, token, options, requestedLength, separator)?.let { return it }
        // Uppercase chat shortcuts may be acronyms (VC, PFV, etc.). Keep them as typed.
        if (raw in abbreviations && WordForms.allUppercase(token)) return null
        val contextual = if (options.accents && raw in ambiguous) ContextualCorrection.accent(raw, left, after, separator, before.length >= requestedLength) else null
        val agreement = if (options.spelling && options.level != "safe") AgreementCorrection.correct(raw, left, before.length >= requestedLength) else null
        // Insert an omitted connector only for a curated, lower-case final token.
        val phrase = if (options.spelling && options.level != "safe" && token == raw)
            PhraseCorrection.correct(raw, left, after, separator, before.length >= requestedLength, options.accents) else null
        val reviewed = if (options.spelling && options.level != "safe" && !WordForms.allUppercase(token) &&
            token.drop(1).none(Char::isUpperCase)) KeyboardLogic.reviewedAutomaticTypo(raw) else null
        val replacement = when {
            phrase != null -> phrase
            options.spelling && raw == "corrigi" && hasInfinitiveContext(left, before.length >= requestedLength) -> "corrigir"
            options.spelling && options.level != "safe" && raw == "vo" && token == raw &&
                separator == " " && after.isBlank() &&
                CorrectionContext.grammarWords(left, before.length >= requestedLength).let {
                    it.lastOrNull() == "eu" && !CorrectionContext.unsafeSubject(it)
                } -> "vou"
            agreement != null -> agreement
            contextual != null -> contextual
            raw.length == 1 -> null
            options.accents && raw !in ambiguous && accents.containsKey(raw) -> accents[raw]
            options.spelling && typos.containsKey(raw) -> typos[raw]
            reviewed != null -> reviewed
            options.spelling && options.level != "safe" && abbreviations.containsKey(raw) -> abbreviations[raw]
            options.accents && options.level != "safe" && raw !in ambiguous -> KeyboardLogic.uniqueAutomaticAccent(raw)
            else -> null
        } ?: if (options.spelling && options.level != "safe" && raw !in ambiguous && token == raw && !VocabularyLexicon.protects(token) && !CityLexicon.contains(token)) {
            options.learnedWord(raw) ?: if (raw !in CorrectionLexicon.variants)
                KeyboardLogic.confidentAutomaticTypo(raw, ready, options.level == "strong") else null
        } else null
        val compensated = replacement ?: if (options.touchWord != null && options.spelling && options.level != "safe" && raw !in ambiguous &&
            token == raw && raw !in CorrectionLexicon.variants && !VocabularyLexicon.recognizes(token) && !CityLexicon.contains(token) &&
            !KeyboardLogic.hasKnownFoldedWord(token)) options.touchWord?.invoke(raw) else null
        val output = compensated?.let { cased(it, token) } ?: return null
        if (output == token) return null
        // Respect the accent switch even for spelling rules that also add marks.
        if (!options.accents && phrase == null && KeyboardLogic.hasAccentChange(raw, output.lowercase(Locale.ROOT))) return null
        return Change(token, output, left.takeLast(24), after)
    }
}
