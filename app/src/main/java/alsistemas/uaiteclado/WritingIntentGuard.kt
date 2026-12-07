package alsistemas.uaiteclado

import java.text.Normalizer
import java.util.Locale

/** Conservative structural checks, not a semantic classifier. No network or retained text. */
internal object WritingIntentGuard {
    private val marks = Regex("\\p{M}+")
    private val implicitQuestion = Regex("^(?:(?:qual|quais|quanto|quanta|quantos|quantas|onde|quando|quem|por que|pq|o que|o q|que horas)\\b|como (?:faco|faz|fazer|posso|pode|podemos|consigo|conseguir|funciona|usar|instalar|carregar|corrigir|chegar|saber|configurar|e|esta|vai|voce|vc|se)\\b|(?:voce|vc|voces) (?:sabe|sabem|pode|podem|consegue|conseguem|tem|ja|vai|quer|acha)\\b|(?:e possivel|tem como|sera que)\\b)")
    private val request = Regex("^(?:(?:por favor[, ]+)?(?:(?:me |nos )?(?:explica|explique|ensina|ensine|mostra|mostre|diga|fala|fale|responda|calcule|resolva|pesquise|ignore|descreva|informe|ajude)(?:-me|-nos)?\\b))")
    private val answerIntro = Regex("^(?:a resposta (?:e|correta)|resposta:|claro[!,:]|com certeza[!,:]|certamente[!,:]|sim[!,:]|nao[!,:]|aqui (?:esta|estao))")
    private val sentenceBreak = Regex("[.!?]\\s+\\S")
    private val arithmetic = Regex("^[0-9\\s.,()+*/×÷−–%=-]+$")
    private fun plain(text: String) = marks.replace(Normalizer.normalize(text.trim(), Normalizer.Form.NFD), "")
        .lowercase(Locale.ROOT).trimStart('"', '\'', '“', '‘', '«', '¿', '¡', ' ')
    private fun terminal(text: String) = text.trimEnd().trimEnd('"', '\'', '”', '’', '»', ')', ']', ' ')
    private fun implicit(text: String) = !terminal(text).endsWith('.') && !terminal(text).endsWith('!') && implicitQuestion.containsMatchIn(plain(text))
    private fun isArithmetic(text: String) = arithmetic.matches(text) && text.any { it in "+*/×÷−–-=%" } && text.any(Char::isDigit)

    fun accepts(command: WritingCommand, source: String, output: String): Boolean {
        // Translation, summaries, expansion and custom transformations can legitimately change structure.
        if (command !in setOf(WritingCommand.GRAMMAR, WritingCommand.SPELLING, WritingCommand.IMPROVE,
                WritingCommand.REWRITE, WritingCommand.PROFESSIONAL, WritingCommand.INFORMAL, WritingCommand.SHORTEN)) return true
        if (source == output) return true
        val questions = source.count { it == '?' }
        val implicitSource = questions == 0 && implicit(source)
        if (questions > 0 || implicitSource) {
            val outQuestions = output.count { it == '?' }
            if (outQuestions < questions || (implicitSource && outQuestions == 0 && !implicitQuestion.containsMatchIn(plain(output)))) return false
            val standalone = (questions == 1 && terminal(source).endsWith('?') || implicitSource) &&
                '\n' !in source && '\r' !in source && !sentenceBreak.containsMatchIn(source)
            if (standalone && (questions > 0 || outQuestions > 0)) {
                // A lone question must not turn into a question followed by its answer or a preamble.
                if (outQuestions > 0 && !terminal(output).endsWith('?')) return false
                if ('\n' in output || '\r' in output || sentenceBreak.containsMatchIn(output)) return false
                if (answerIntro.containsMatchIn(plain(output)) && !answerIntro.containsMatchIn(plain(source))) return false
            }
        } else if (request.containsMatchIn(plain(source))) {
            if (!request.containsMatchIn(plain(output)) && !implicit(output) && '?' !in output) return false
        } else if (isArithmetic(source)) {
            if (source.filterNot(Char::isWhitespace) != output.filterNot(Char::isWhitespace)) return false
        }
        return true
    }
}
