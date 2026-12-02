package com.alsistemas.uaiteclado

import java.text.Normalizer
import java.util.Locale

/** Conservative word-boundary policy; never applies a prefix completion as a correction. */
object AutoCorrection {
    data class Options(val enabled: Boolean = true, val accents: Boolean = true,
        val spelling: Boolean = true, val level: String = "balanced",
        val protectedWord: (String) -> Boolean = { false },
        val learnedWord: (String) -> String? = { null })
    data class Change(val original: String, val replacement: String, val left: String, val right: String) {
        fun undo(separator: String) = Undo(original, left + replacement + separator, right, replacement.length + separator.length)
    }
    data class Undo(val original: String, val expectedBefore: String, val expectedAfter: String, val deleteLength: Int) {
        fun matches(before: String?, after: String?, selected: Boolean): Boolean =
            !selected && before != null && after != null && before.endsWith(expectedBefore) && after == expectedAfter
        // The guard is not removed. It helps detect unexpected cursor/editor changes.
    }
    private val plainWord = Regex("[\\p{L}\\p{M}]{1,32}")
    private val accents = mapOf(
        "estao" to "estão", "nao" to "não", "tambem" to "também", "voce" to "você", "voces" to "vocês",
        "propria" to "própria", "proprio" to "próprio", "proprias" to "próprias", "proprios" to "próprios",
        "coracao" to "coração", "coracoes" to "corações", "cafe" to "café", "cafes" to "cafés",
        "facil" to "fácil", "dificil" to "difícil", "informacao" to "informação", "informacoes" to "informações",
        "amanha" to "amanhã", "ja" to "já", "so" to "só", "ate" to "até", "entao" to "então",
        "ola" to "olá", "obrigacao" to "obrigação", "onibus" to "ônibus", "agua" to "água",
        "saude" to "saúde", "duvida" to "dúvida", "duvidas" to "dúvidas", "numero" to "número",
        "numeros" to "números", "musica" to "música", "musicas" to "músicas", "portugues" to "português",
        "ingles" to "inglês", "eletronica" to "eletrônica", "tecnologico" to "tecnológico",
        "possivel" to "possível", "impossivel" to "impossível", "necessario" to "necessário",
        "necessaria" to "necessária", "automatico" to "automático", "automatica" to "automática",
        "atualizacao" to "atualização", "atualizacoes" to "atualizações", "configuracao" to "configuração",
        "configuracoes" to "configurações", "digitação" to "digitação", "digitacao" to "digitação",
        "correcao" to "correção", "correcoes" to "correções", "sugestao" to "sugestão", "sugestoes" to "sugestões",
        "pontuacao" to "pontuação", "aplicacao" to "aplicação", "instalacao" to "instalação",
        "conexao" to "conexão", "conexoes" to "conexões", "versao" to "versão", "versoes" to "versões",
        "proximo" to "próximo", "proxima" to "próxima", "ultimo" to "último", "ultima" to "última",
        "rapido" to "rápido", "rapida" to "rápida", "codigo" to "código", "codigos" to "códigos",
        "memoria" to "memória", "historico" to "histórico", "bateria" to "bateria", "energetica" to "energética",
        "eletrica" to "elétrica", "eletrico" to "elétrico", "atencao" to "atenção", "situacao" to "situação",
        "solucao" to "solução", "questao" to "questão", "reuniao" to "reunião", "familia" to "família",
        "mae" to "mãe", "irmao" to "irmão", "irma" to "irmã", "ninguem" to "ninguém", "alguem" to "alguém",
        "alem" to "além", "parabens" to "parabéns", "otimo" to "ótimo", "otima" to "ótima",
        "gratis" to "grátis", "util" to "útil", "incrivel" to "incrível", "disponivel" to "disponível",
        "nações" to "nações", "acao" to "ação", "acoes" to "ações", "opcao" to "opção", "opcoes" to "opções",
        "experiencia" to "experiência", "noticia" to "notícia", "noticias" to "notícias", "aniversario" to "aniversário",
        "sabado" to "sábado", "terca" to "terça", "mes" to "mês", "ferias" to "férias", "pao" to "pão",
        "feijao" to "feijão", "acucar" to "açúcar", "almoco" to "almoço", "ceu" to "céu", "arvore" to "árvore",
        "passaro" to "pássaro", "caminhao" to "caminhão", "combustivel" to "combustível", "preco" to "preço",
        "transferencia" to "transferência", "frequencia" to "frequência", "preferencia" to "preferência",
        "dicionario" to "dicionário", "dicionarios" to "dicionários", "ortografico" to "ortográfico",
        "ortografica" to "ortográfica", "latencia" to "latência", "disponiveis" to "disponíveis"
    ).filter { it.key != it.value }
    private val typos = mapOf(
        "propra" to "própria", "propriaa" to "própria", "travalhe" to "trabalhe", "travalho" to "trabalho",
        "travalhar" to "trabalhar", "presiso" to "preciso", "presisava" to "precisava", "concerteza" to "com certeza",
        "comcerteza" to "com certeza", "derrepente" to "de repente", "denovo" to "de novo", "porisso" to "por isso",
        "obrgado" to "obrigado", "obrigdo" to "obrigado", "obrgada" to "obrigada", "nescessario" to "necessário",
        "nescessaria" to "necessária", "excessao" to "exceção", "excessão" to "exceção", "enchergar" to "enxergar",
        "ancioso" to "ansioso", "anciosa" to "ansiosa", "paralização" to "paralisação", "atraz" to "atrás",
        "muinto" to "muito", "tecaldo" to "teclado", "teclaso" to "teclado", "biccleta" to "bicicleta",
        "menssagem" to "mensagem", "mensgaem" to "mensagem", "coracoa" to "coração", "computdor" to "computador",
        "atualizcao" to "atualização", "atualizacão" to "atualização", "corrigirir" to "corrigir",
        "digtiar" to "digitar", "aplicatvio" to "aplicativo", "funcioan" to "funciona",
        "travallho" to "trabalho", "tecldao" to "teclado", "corrreção" to "correção",
        "desenvolvimneto" to "desenvolvimento", "configuracão" to "configuração",
        "correçao" to "correção", "sugestaoes" to "sugestões", "tecllado" to "teclado",
        "desenvolvimetno" to "desenvolvimento", "aplicaitvo" to "aplicativo",
        "autocoreção" to "autocorreção", "comfiguração" to "configuração", "aplicatvo" to "aplicativo", "autocorrecaoo" to "autocorreção",
        "mehorias" to "melhorias", "implrmente" to "implemente", "melhrar" to "melhorar",
        "corecao" to "correção", "aprendziado" to "aprendizado", "inteligetne" to "inteligente",
        "tranferencia" to "transferência", "establidade" to "estabilidade", "desempenhp" to "desempenho",
        "ortogarfia" to "ortografia", "dicionairo" to "dicionário", "trasnferencia" to "transferência",
        "apredizado" to "aprendizado", "sugestoess" to "sugestões", "confgiuração" to "configuração"
    )
    private val abbreviations = mapOf("vc" to "você", "vcs" to "vocês", "tbm" to "também", "tmb" to "também", "pfv" to "por favor")
    // Common valid alternatives: no dictionary-only accent conversion for these forms.
    internal val ambiguous = setOf("ate", "agua", "experiencia", "vo", "e", "esta", "estas", "este", "tem", "vem", "por", "pode", "for", "forma", "sabia", "sabias", "secretaria", "secretarias", "pais", "avo", "avos", "publico", "publica", "numero", "numeros", "medico", "medica", "pratica", "pratico", "critica", "critico", "fabrica", "fabricas", "duvida", "duvidas", "musica", "musicas", "noticia", "noticias", "copia", "copias", "historico", "memoria", "inicio", "apoio", "apoia", "fluido", "gratuito", "ruim", "sai", "saia", "nunca", "pelo", "pela", "nos", "as", "a", "o", "se", "que", "como", "la", "da", "de", "do", "dos", "das")
    // Resolve only a few unambiguous local phrase patterns; do not rewrite entire sentences.
    private val modalCues = setOf("poderia", "pode", "podemos", "deve", "deveria", "precisa", "preciso", "vamos")
    private val infinitiveCues = setOf("atuar", "revisar", "verificar", "analisar", "trabalhar")
    private fun hasInfinitiveContext(left: String, truncated: Boolean): Boolean {
        val words = CorrectionContext.words(left, truncated).takeLast(3)
        return words.size == 3 && words[0] in modalCues && words[1] in infinitiveCues && words[2] == "e"
    }
    fun isBoundary(text: String) = text.length == 1 && text[0] in " \n\t,.;:!?"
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
        // Uppercase chat shortcuts may be acronyms (VC, PFV, etc.). Keep them as typed.
        if (raw in abbreviations && WordForms.allUppercase(token)) return null
        val contextual = if (options.accents && raw in ambiguous) ContextualCorrection.accent(raw, left, after, separator, before.length >= requestedLength) else null
        val agreement = if (options.spelling && options.level != "safe") AgreementCorrection.correct(raw, left, before.length >= requestedLength) else null
        // Insert an omitted connector only for a curated, lower-case final token.
        val phrase = if (options.spelling && options.level != "safe" && token == raw)
            PhraseCorrection.correct(raw, left, after, separator, before.length >= requestedLength, options.accents) else null
        val replacement = when {
            phrase != null -> phrase
            options.spelling && raw == "corrigi" && hasInfinitiveContext(left, before.length >= requestedLength) -> "corrigir"
            options.spelling && options.level != "safe" && raw == "vo" && token == raw &&
                separator == " " && after.isBlank() &&
                CorrectionContext.words(left, before.length >= requestedLength).let {
                    it.lastOrNull() == "eu" && !CorrectionContext.unsafeSubject(it)
                } -> "vou"
            agreement != null -> agreement
            contextual != null -> contextual
            raw.length == 1 -> null
            options.accents && raw !in ambiguous && accents.containsKey(raw) -> accents[raw]
            options.spelling && typos.containsKey(raw) -> typos[raw]
            options.spelling && options.level != "safe" && abbreviations.containsKey(raw) -> abbreviations[raw]
            options.accents && options.level != "safe" && raw !in ambiguous -> KeyboardLogic.uniqueAutomaticAccent(raw)
            else -> null
        } ?: if (options.spelling && options.level != "safe" && raw !in ambiguous && token == raw && !VocabularyLexicon.protects(token)) {
            options.learnedWord(raw) ?: KeyboardLogic.confidentAutomaticTypo(raw, ready, options.level == "strong")
        } else null
        val output = replacement?.let { cased(it, token) } ?: return null
        if (output == token) return null
        // Respect the accent switch even for spelling rules that also add marks.
        if (!options.accents && phrase == null && KeyboardLogic.hasAccentChange(raw, output.lowercase(Locale.ROOT))) return null
        return Change(token, output, left.takeLast(24), after)
    }
}
