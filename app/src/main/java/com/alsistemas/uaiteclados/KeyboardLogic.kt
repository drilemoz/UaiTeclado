package com.alsistemas.uaiteclados

object KeyboardLogic {
    val letters = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    val accents = mapOf('a' to "áàâãä", 'e' to "éèêë", 'i' to "íìîï", 'o' to "óòôõö", 'u' to "úùûü", 'c' to "ç", 'n' to "ñ", 's' to "ß", 'y' to "ýÿ")
    // Ordem editorial aproximada de uso; nenhuma palavra vem do histórico do usuário.
    private val words = ("""
        a o de que e do da em um uma para com não é eu você se na no por mais as os
        como mas foi ao ele ela seu sua isso já ou ser quando muito há nos sobre
        meu minha tem também até só mesmo bem pode agora ainda tudo quero vou estou
        bom boa dia noite tarde obrigado obrigada olá oi sim nada aqui ali lá onde
        hoje amanhã ontem então depois antes sempre nunca talvez claro certo verdade
        nós vocês eles elas nossa nosso seus suas meus minhas deles delas quem qual
        quais quanto quantos porque porquê pois porém embora enquanto desde entre
        dentro fora perto longe acima abaixo através além junto contra durante
        cada outro outra outros outras algum alguma alguns algumas nenhum nenhuma
        qualquer quaisquer algo alguém ninguém todos todas todo toda tanto tanta
        pouco pouca muitos muitas menos demais melhor pior maior menor primeiro
        primeira segundo terceira terceiro último última próximo próxima novo nova
        grande pequeno pequena mesmo mesma diferente igual fácil difícil possível
        impossível importante necessário necessária preciso precisando precisar
        pode posso podemos poderia podemos conseguem consegue conseguir consigo
        tenho temos tinha tinham terá terão tive teve ter havia haver está estão
        estamos estava estavam estar esteja seja sejam sou somos são eram era
        fui foram fomos ir vai vamos vão iria venho vem vêm vir venha chegou
        chegar chega chegando saí saiu sair saída entra entrar entrada voltar
        volta voltou vou fazer faço faz fazem fazendo feito fez fiz fizeram
        falar falo fala falou falando dizer digo disse dizendo saber sei sabe
        sabemos sabia soube conhecer conheço conhece entender entendo entende
        entendi aprender aprendo explicar explicação perguntar pergunta resposta
        responder pedir peço pede pediu querer quer queremos queria gostar gosto
        gosta gostamos gostaríamos amar amo amor feliz felicidade triste tristeza
        sentir sinto sente sentindo pensar penso pensa pensamento ideia ideias
        achar acho acha achei tentar tento tenta tentei esperar espero espera
        esperamos lembrar lembro lembra esquecer esqueci esqueceremos ajudar ajuda
        ajudo ajudando precisar preciso precisa usar uso usa usando levar levo
        leva trazer trago traz passar passo passa passou ficar fico fica ficou
        encontrar encontro encontrei ver vejo vê viu vimos olhar olho olha olhei
        ouvir ouço ouve ouvi ouviram ler leio lê leitura escrever escrevo escreve
        escrevi escrito digitar digito digitação palavra palavras texto mensagem
        mensagens conversa conversar conversando telefone celular computador
        teclado teclados aplicativo aplicativos sistema sistemas programa
        programação código códigos arquivo arquivos pasta pastas versão versões
        atualização atualizações atualizar atualizado instalação instalar instalado
        configurações configuração configurar internet conexão conectado desconectado
        rede redes senha senhas segurança seguro segura privacidade informação
        informações notícia notícias pesquisa pesquisar resultado resultados
        foto fotos imagem imagens vídeo vídeos áudio música músicas jogo jogos
        Brasil brasileiro brasileira cidade cidades estado estados país países
        Minas Gerais São Paulo Rio Janeiro Belo Horizonte
        casa casas rua ruas estrada estradas rodovia rodovias caminho caminhos
        bicicleta bicicletas pedal pedalar viagem viagens viajar transporte ônibus
        carro carros caminhão caminhões moto motos posto postos combustível
        combustíveis gasolina álcool etanol diesel preço preços dinheiro pagamento
        pagar compra compras comprar vender venda valor valores reais real centavos
        trabalho trabalhar emprego serviço serviços escola escolas estudo estudar
        estudante professor professora aula aulas livro livros universidade
        ciência tecnologia energia elétrica eletrônica solar bateria baterias
        água comida alimento alimentos arroz feijão pão café leite carne frango
        almoço jantar manhã manhãs hora horas minuto minutos tempo tempos mês
        meses ano anos semana semanas domingo segunda terça quarta quinta sexta
        sábado janeiro fevereiro março abril maio junho julho agosto setembro
        outubro novembro dezembro família famílias mãe mães pai pais filho filha
        filhos irmão irmã irmãos amigo amiga amigos amigas pessoa pessoas gente
        criança crianças homem homens mulher mulheres saúde hospital médico médica
        remédio consulta cidade comunidade mundo vida viver vivo viva aniversário
        festa festas natal anoitecer sol chuva céu nuvem vento calor frio natureza
        animal animais cachorro cachorros gato gatos pássaro pássaros árvore
        árvores flor flores coração corações ação ações atenção solução soluções
        situação situações condição condições questão questões decisão decisões
        razão razões emoção emoções educação proteção produção organização
        comunicação comunicação organização função funções opção opções direção
        direções reunião reuniões relação relações notícia notícia política
        economia ciência história matemática português inglês espanhol francês
        açúcar açougue açúcar amanhã também alguém ninguém você vocês nós
        café cafés avó avô avós bebê bebês ônibus útil úteis possível impossível
        saúde saída entrada dúvida dúvidas número números nível níveis órgão
        órgãos público pública públicos públicas básico básica rápido rápida
        devagar ótimo ótima excelente incrível difícil facilidade disponível
        disponível grátis gratuito gratuita último última único única próximo
        próxima ótimo obrigada obrigado desculpa desculpe licença favor prazer
        parabéns beleza legal tranquilo tranquila certo certeza sucesso abraço
        abraços beijo beijos saudade saudades alegria paz cuidado cuidados
        informação experiência experiências começo começar início iniciar
        terminar terminei final finalizar continuar continua próximo próxima
        correto correção corrigir corrigido problema problemas erro erros teste
        testes testar testado verificar verificação funcionar funciona funcionando
        funcionou melhorar melhoria melhorias mudança mudanças mudar mudou
        abrir aberto fechar fechado salvar salvo apagar apagado copiar copiado
        colar mover movido adicionar remover selecionar selecionado enviar enviado
        receber recebido baixar baixado download botão botões tela telas janela
        janelas tema claro escuro automático automática manual altura largura
        tamanho posição posições ajuste ajustes opção opções símbolo símbolos
        acento acentos pontuação vírgula ponto espaço espaços letra letras
        português digitação sugestão sugestões teclado edição editar original
        nova novo novidades exemplo exemplos maneira forma formas jeito jeito
        atenção cuidado calma rápido lentamente urgente urgente certamente
        realmente provavelmente principalmente normalmente exatamente novamente
        atualmente anteriormente finalmente somente apenas inclusive ainda
        aproximadamente completamente diretamente automaticamente manualmente
    """).trim().split(Regex("\\s+")).map { it.lowercase(java.util.Locale.ROOT) }.distinct()

    private val locale = java.util.Locale.ROOT
    private val marks = Regex("\\p{M}+")
    private fun fold(text: String): String = java.text.Normalizer.normalize(
        text.lowercase(locale), java.text.Normalizer.Form.NFD
    ).replace(marks, "")

    private fun canonical(text: String): String = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFC)
    // The unaccented positions remain flexible; explicit accents constrain completions.
    internal fun preservesTypedAccents(word: String, typed: String, foldedTyped: String): Boolean {
        if (typed == foldedTyped) return true
        if (typed.length != foldedTyped.length || word.length < typed.length) return false
        return typed.indices.all { i -> typed[i] == foldedTyped[i] || word[i] == typed[i] }
    }
    private fun allUppercase(text: String): Boolean = text.count { it.isLetter() } > 1 &&
        text.filter { it.isLetter() }.all { it.isUpperCase() }
    private data class Entry(val word: String, val folded: String, val rank: Int, val frequency: Long? = null)
    // Built once; matching prefixes occupy a contiguous range in this index.
    private val editorialWords = words.toHashSet()
    private val fallbackDictionary = words.mapIndexed { rank, word -> Entry(word, fold(word), rank) }
        .sortedBy { it.folded }
    private var dictionary = fallbackDictionary
    private val validWord = Regex("[a-záàâãéêíóôõúüç]{1,32}")

    // Parse and sort outside the monitor so typing can continue on the fallback.
    // Entries with corpus counts rank ahead of unmeasured editorial words.
    internal fun installFrequencyDictionary(reader: java.io.Reader, minimumEntries: Int = 30000): Int {
        val frequencies = HashMap<String, Long>()
        reader.buffered().useLines { lines ->
            lines.forEach { line ->
                val fields = line.split('\t', limit = 2)
                if (fields.size == 2 && validWord.matches(fields[0])) {
                    val count = fields[1].toLongOrNull() ?: 0L
                    if (count > 0) frequencies[fields[0]] = maxOf(count, frequencies[fields[0]] ?: 0L)
                }
            }
        }
        if (frequencies.size < minimumEntries || frequencies.size > 50000) return 0
        val ranked = frequencies.entries.sortedWith(compareByDescending<Map.Entry<String, Long>> { it.value }.thenBy { it.key })
            .map { it.key } + words.filterNot { frequencies.containsKey(it) }
        val index = ranked.mapIndexed { rank, word -> Entry(word, fold(word), rank, frequencies[word]) }.sortedBy { it.folded }
        synchronized(cacheLock) { dictionary = index; cache.clear(); cacheEpoch++ }
        return index.size
    }

    internal fun resetFrequencyDictionaryForTest() = synchronized(cacheLock) {
        dictionary = fallbackDictionary
        cache.clear()
        cacheEpoch++
    }
    private val cacheLock = Any()
    private var cacheEpoch = 0L
    private const val CACHE_LIMIT = 128
    private val cache = object : LinkedHashMap<String, List<String>>(CACHE_LIMIT, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<String>>?): Boolean = size > CACHE_LIMIT
    }

    fun clearSuggestionCache() { synchronized(cacheLock) { cache.clear(); cacheEpoch++ } }
    internal fun suggestionCacheEpoch(): Long = synchronized(cacheLock) { cacheEpoch }

    private fun lowerBound(dictionary: List<Entry>, prefix: String): Int {
        var low = 0
        var high = dictionary.size
        while (low < high) {
            val mid = (low + high) ushr 1
            if (dictionary[mid].folded < prefix) low = mid + 1 else high = mid
        }
        return low
    }

    // Editorial expansions are optional suggestions, including multi-word expressions.
    // Never use these to silently replace text, even if the spelling exists in the corpus.
    private val commonCorrections = mapOf(
        "vc" to "você", "vcs" to "vocês", "tbm" to "também", "tmb" to "também",
        "obg" to "obrigado", "obgd" to "obrigado", "obrgado" to "obrigado",
        "qnd" to "quando", "qdo" to "quando", "hj" to "hoje", "msg" to "mensagem",
        "blz" to "beleza", "vlw" to "valeu", "pfv" to "por favor",
        "concerteza" to "com certeza", "derrepente" to "de repente", "denovo" to "de novo",
        "porisso" to "por isso", "presiso" to "preciso",
        "nescessario" to "necessário", "excessao" to "exceção", "excessão" to "exceção",
        "enchergar" to "enxergar", "anciosos" to "ansiosos", "ancioso" to "ansioso",
        "paralização" to "paralisação", "atraz" to "atrás", "comcerteza" to "com certeza",
        "muinto" to "muito", "obrigdo" to "obrigado", "tecaldo" to "teclado"
    )
    private const val MAX_EDIT_LENGTH = 20
    private const val ALPHABET = "abcdefghijklmnopqrstuvwxyz"

    // Approximate physical QWERTY positions (in half-key units), matching the
    // staggered rows of the IME. No touch coordinates or typing history retained.
    private val neighborCosts: Array<IntArray> = run {
        val x = IntArray(26)
        val y = IntArray(26)
        val offsets = intArrayOf(0, 1, 3)
        letters.forEachIndexed { row, line -> line.forEachIndexed { col, c ->
            x[c - 'a'] = col * 2 + offsets[row]
            y[c - 'a'] = row
        } }
        Array(26) { a -> IntArray(26) { b ->
            if (a == b || (kotlin.math.abs(y[a] - y[b]) <= 1 &&
                    kotlin.math.abs(x[a] - x[b]) <= 2)) 0 else 2
        } }
    }
    internal fun substitutionPenalty(typed: Char, expected: Char): Int =
        if (typed in 'a'..'z' && expected in 'a'..'z') neighborCosts[typed - 'a'][expected - 'a'] else 2

    private data class Correction(val entry: Entry, val penalty: Int) {
        // Frequency remains important: a very common word can beat a rare neighbor.
        val score: Long get() = (entry.rank.toLong() + 1) * (4 + penalty * 2)
    }
    private fun betterCorrection(a: Correction, b: Correction): Boolean =
        a.score < b.score || (a.score == b.score && (a.penalty < b.penalty ||
            (a.penalty == b.penalty && a.entry.rank < b.entry.rank)))
    private fun offerCorrection(best: MutableList<Correction>, entry: Entry, penalty: Int, limit: Int) {
        val candidate = Correction(entry, penalty)
        val duplicate = best.indexOfFirst { it.entry.folded == entry.folded }
        if (duplicate >= 0) {
            if (!betterCorrection(candidate, best[duplicate])) return
            best.removeAt(duplicate)
        }
        val insertion = best.indexOfFirst { betterCorrection(candidate, it) }.let { if (it < 0) best.size else it }
        if (insertion < limit) {
            best.add(insertion, candidate)
            if (best.size > limit) best.removeAt(best.lastIndex)
        }
    }

    // One edit: same candidate set as before, but rank by frequency and geometry.
    private fun nearbyWords(dictionary: List<Entry>, normalized: String, limit: Int,
        accept: (Entry, Int) -> Boolean = { _, _ -> true }): List<String> {
        if (limit <= 0 || normalized.length !in 4..MAX_EDIT_LENGTH ||
            normalized.any { it !in 'a'..'z' }) return emptyList()
        val best = ArrayList<Correction>(limit)
        fun probe(candidate: String, penalty: Int) {
            if (candidate == normalized) return
            var i = lowerBound(dictionary, candidate)
            while (i < dictionary.size && dictionary[i].folded == candidate) {
                val entry = dictionary[i++]
                if (accept(entry, penalty)) offerCorrection(best, entry, penalty, limit)
            }
        }
        for (i in normalized.indices) {
            val left = normalized.substring(0, i)
            val right = normalized.substring(i + 1)
            if (i == 0 || normalized[i] != normalized[i - 1]) probe(left + right, 1)
            if (i + 1 < normalized.length && normalized[i] != normalized[i + 1]) {
                probe(left + normalized[i + 1] + normalized[i] + normalized.substring(i + 2), 0)
            }
            for (c in ALPHABET) if (c != normalized[i]) probe(left + c + right, substitutionPenalty(normalized[i], c))
        }
        for (i in 0..normalized.length) {
            val left = normalized.substring(0, i)
            val right = normalized.substring(i)
            for (c in ALPHABET) if (i == 0 || c != normalized[i - 1]) probe(left + c + right, 1)
        }
        return best.map { it.entry.word }
    }

    // Two edits: traverse the implicit trie. Encode distance and geometry in
    // one integer, so the primary edit-distance limit remains unchanged.
    private const val MAX_TWO_EDIT_LENGTH = 16
    private const val TWO_EDIT_NODE_BUDGET = 12000
    private const val EDIT_UNIT = 128 // larger than any accumulated penalty at these lengths
    private fun twoEditWords(dictionary: List<Entry>, normalized: String, limit: Int, excluded: Set<String>): List<String> {
        if (limit <= 0 || normalized.length !in 6..MAX_TWO_EDIT_LENGTH ||
            normalized.any { it !in 'a'..'z' }) return emptyList()
        val length = normalized.length
        val maxDepth = length + 2
        val rows = Array(maxDepth + 1) { IntArray(length + 1) }
        for (j in 0..length) rows[0][j] = j * (EDIT_UNIT + 1)
        val best = ArrayList<Correction>(limit)
        val excludedForms = excluded.mapTo(HashSet()) { fold(it) }
        var visited = 0
        fun visit(start: Int, end: Int, depth: Int, previousChar: Char) {
            var i = start
            val terminalCost = rows[depth][length]
            while (i < end && dictionary[i].folded.length == depth) {
                if (terminalCost / EDIT_UNIT == 2 && dictionary[i].folded !in excludedForms) {
                    offerCorrection(best, dictionary[i], terminalCost % EDIT_UNIT, limit)
                }
                i++
            }
            if (depth >= maxDepth) return
            while (i < end && visited < TWO_EDIT_NODE_BUDGET) {
                val c = dictionary[i].folded[depth]
                var low = i + 1
                var high = end
                while (low < high) {
                    val mid = (low + high) ushr 1
                    if (dictionary[mid].folded[depth] <= c) low = mid + 1 else high = mid
                }
                val next = low
                visited++
                val row = rows[depth + 1]
                val prev = rows[depth]
                row[0] = (depth + 1) * (EDIT_UNIT + 1)
                var minimum = row[0]
                for (j in 1..length) {
                    val typed = normalized[j - 1]
                    val substitution = if (c == typed) 0 else EDIT_UNIT + substitutionPenalty(typed, c)
                    var cost = minOf(prev[j] + EDIT_UNIT + 1, row[j - 1] + EDIT_UNIT + 1, prev[j - 1] + substitution)
                    if (depth > 0 && j > 1 && c == normalized[j - 2] && previousChar == typed) {
                        cost = minOf(cost, rows[depth - 1][j - 2] + EDIT_UNIT)
                    }
                    row[j] = cost
                    minimum = minOf(minimum, cost)
                }
                if (minimum / EDIT_UNIT <= 2) visit(i, next, depth + 1, c)
                i = next
            }
        }
        visit(0, dictionary.size, 0, '\u0000')
        return best.map { it.entry.word }
    }

    // Exact-token lookups only: these are safe to use at the space key, without a fuzzy scan.
    internal fun uniqueAutomaticAccent(raw: String): String? {
        if (raw != fold(raw) || raw.length !in 3..32) return null
        val index = synchronized(cacheLock) { dictionary }
        var i = lowerBound(index, raw)
        var candidate: String? = null
        while (i < index.size && index[i].folded == raw) {
            val entry = index[i++]
            if (entry.word == raw) return null // do not change an independently valid spelling
            if (candidate != null && candidate != entry.word) return null
            // Require a trusted editorial word or measured corpus evidence.
            if (entry.word in editorialWords || (entry.frequency ?: 0) >= 1000) candidate = entry.word
            else return null
        }
        return candidate
    }
    internal fun hasAccentChange(raw: String, replacement: String): Boolean =
        replacement != fold(replacement) && replacement != raw

    // Balanced and strong modes use only already computed candidates, not a new fuzzy scan on the UI thread.
    internal fun confidentAutomaticTypo(raw: String, ready: List<String>, strong: Boolean): String? {
        if (raw != fold(raw) || raw.length !in 5..20 || raw in editorialWords) return null
        val index = synchronized(cacheLock) { dictionary }
        fun exact(word: String): Entry? {
            val key = fold(word); var i = lowerBound(index, key)
            while (i < index.size && index[i].folded == key) {
                val entry = index[i++]; if (entry.word == word) return entry
            }
            return null
        }
        val originalCount = exact(raw)?.frequency ?: 0L
        if (originalCount >= 1000 || (!strong && exact(raw) != null)) return null
        val candidates = ready.map { canonical(it.lowercase(locale)) }.distinct().filter { word ->
            word != raw && !fold(word).startsWith(raw) && oneCloseEdit(raw, fold(word))
        }.mapNotNull { exact(it) }.sortedByDescending { it.frequency ?: 0L }
        val best = candidates.firstOrNull() ?: return null
        val count = best.frequency ?: return null
        val second = candidates.getOrNull(1)?.frequency ?: 0L
        val minCount = if (strong) 5000L else 20000L
        val ratio = if (strong) 10 else 20
        return best.word.takeIf { count >= minCount && count / 20 >= originalCount && count / ratio >= second }
    }
    private fun oneCloseEdit(a: String, b: String): Boolean {
        if (a == b || a.any { it !in 'a'..'z' } || b.any { it !in 'a'..'z' }) return false
        if (a.length == b.length) {
            val differences = a.indices.filter { a[it] != b[it] }
            return (differences.size == 1 && substitutionPenalty(a[differences[0]], b[differences[0]]) == 0) ||
                (differences.size == 2 && differences[1] == differences[0]+1 && a[differences[0]] == b[differences[1]] && a[differences[1]] == b[differences[0]])
        }
        if (kotlin.math.abs(a.length - b.length) != 1) return false
        val longer = if (a.length > b.length) a else b
        val shorter = if (a.length > b.length) b else a
        return longer.indices.any { longer.removeRange(it, it+1) == shorter }
    }

    fun suggestions(prefix: String): List<String> = suggestions(prefix, suggestionCacheEpoch())

    private fun suggestions(prefix: String, requestEpoch: Long): List<String> {
        if (prefix.isBlank()) return listOf("Eu", "Olá", "Tudo")
        if (prefix.length > 32) return listOf(prefix)
        // Capture an immutable dictionary snapshot. The expensive search never holds the cache lock.
        val dictionary = synchronized(cacheLock) {
            if (requestEpoch == cacheEpoch) cache[prefix]?.let { return it }
            dictionary
        }
        val p = canonical(prefix.lowercase(locale))
        val normalized = fold(p)
        if (normalized.isEmpty()) return listOf(prefix)
        var first: Entry? = null
        var second: Entry? = null
        var knownWord = false
        var highestFrequency = 0L
        var trustedMatch = false
        var measuredMatch = false
        fun score(e: Entry): Int = when {
            e.folded == normalized -> 0
            e.word.startsWith(p) -> 1
            else -> 2
        }
        fun better(e: Entry, other: Entry?): Boolean = other == null ||
            score(e) < score(other) || (score(e) == score(other) && e.rank < other.rank)
        var i = lowerBound(dictionary, normalized)
        while (i < dictionary.size) {
            val entry = dictionary[i++]
            if (!entry.folded.startsWith(normalized)) break
            if (entry.folded == normalized) knownWord = true
            if (!preservesTypedAccents(entry.word, p, normalized)) continue
            if (entry.frequency != null) {
                measuredMatch = true
                highestFrequency = maxOf(highestFrequency, entry.frequency)
            }
            if (entry.word in editorialWords) trustedMatch = true
            if (entry.word == p) continue
            if (better(entry, first)) { second = first; first = entry }
            else if (better(entry, second)) second = entry
        }
        val options = LinkedHashSet<String>(2)
        val editorial = commonCorrections[p] ?: commonCorrections[normalized]
        if (editorial != null && editorial != p) options.add(editorial)
        // A noisy subtitle spelling or rare completion should not hide a much
        // more frequent close correction. Require measured evidence; never
        // override the original text or the trusted editorial vocabulary.
        if (editorial == null && p == normalized && normalized.length in 5..MAX_EDIT_LENGTH &&
            measuredMatch && !trustedMatch && highestFrequency in 1..999) {
            val strong = nearbyWords(dictionary, normalized, 1) { entry, penalty ->
                val count = entry.frequency ?: 0L
                penalty <= 1 && count >= 1000 && count / 20 >= highestFrequency
            }
            options.addAll(strong)
        }
        listOfNotNull(first, second).forEach { if (options.size < 2) options.add(it.word) }
        // Keep ordinary completions and accent corrections ahead of fuzzy guesses.
        if (!knownWord && options.size < 2) {
            nearbyWords(dictionary, normalized, 2).forEach { if (options.size < 2 && it != p) options.add(it) }
            if (options.size < 2) {
                twoEditWords(dictionary, normalized, 2 - options.size, options).forEach { options.add(it) }
            }
        }
        val uppercase = allUppercase(prefix)
        val result = listOf(prefix) + options.map { word ->
            when {
                uppercase -> word.uppercase(locale)
                prefix.first().isUpperCase() -> word.replaceFirstChar(Char::uppercaseChar)
                else -> word
            }
        }.filter { canonical(it) != canonical(prefix) }.distinct()
        synchronized(cacheLock) {
            if (requestEpoch == cacheEpoch) cache[prefix] = result
        }
        return result
    }

    // Only the current editor suffix is used; no phrase history or user learning.
    data class SuggestionContext(val prefix: String, val previous: List<String>,
        val clause: EditorTextRules.Clause? = null)

    fun suggestionContext(before: String, requestedLength: Int = 96): SuggestionContext? {
        val prefix = editablePrefix(before, requestedLength) ?: return null
        return EditorTextRules.context(before, prefix, requestedLength)
    }

    fun suggestions(context: SuggestionContext): List<String> = suggestions(context, suggestionCacheEpoch())

    internal fun suggestions(context: SuggestionContext, requestEpoch: Long): List<String> {
        val prefix = context.prefix
        val previous = context.previous.takeLast(2)
        val predictions = context.clause?.let { EditorTextRules.predictClause(it, prefix) }
            ?: ContextWords.predict(previous, prefix)
        if (prefix.isEmpty()) return if (predictions.isEmpty()) suggestions(prefix, requestEpoch) else predictions.take(3)
        val base = suggestions(prefix, requestEpoch)
        if (predictions.isEmpty() || prefix.length > 32) return base
        val normalized = fold(prefix)
        val lower = canonical(prefix.lowercase(locale))
        val editorial = commonCorrections[lower] ?: commonCorrections[normalized]
        val options = LinkedHashSet<String>()
        // Keep explicit spelling and accent corrections ahead of contextual completions.
        base.drop(1).filter { fold(it) == normalized || (editorial != null && it.equals(editorial, ignoreCase = true)) }.forEach { options.add(it) }
        for (word in predictions) {
            if (!preservesTypedAccents(word, lower, normalized)) continue
            val cased = when {
                allUppercase(prefix) -> word.uppercase(locale)
                prefix.first().isUpperCase() -> word.replaceFirstChar(Char::uppercaseChar)
                else -> word
            }
            if (canonical(cased) != canonical(prefix)) options.add(cased)
        }
        options.addAll(base.drop(1))
        return listOf(prefix) + options.take(2)
    }

    // null: contexto indisponível ou palavra possivelmente truncada; não substituir.
    fun editablePrefix(before: String, requestedLength: Int = 48): String? {
        val prefix = before.takeLastWhile { it.isLetter() || Character.getType(it) == Character.NON_SPACING_MARK.toInt() }
        if (prefix.length > 32 || (before.length >= requestedLength && prefix.length == before.length)) return null
        return prefix
    }

    fun isInsideWord(after: String): Boolean = after.firstOrNull()?.let {
        it.isLetter() || Character.getType(it) == Character.NON_SPACING_MARK.toInt()
    } ?: false

    fun canReplaceSuggestion(expected: String, actual: String?, hasSelection: Boolean): Boolean =
        !hasSelection && actual != null && expected == actual

    fun isNewer(candidate: String, current: String): Boolean {
        fun parts(s: String): List<Int>? {
            val match = Regex("^v?(\\d+)\\.(\\d+)\\.(\\d+)(?:-alpha\\.(\\d+))?$").matchEntire(s) ?: return null
            return listOf(match.groupValues[1].toIntOrNull() ?: return null, match.groupValues[2].toIntOrNull() ?: return null, match.groupValues[3].toIntOrNull() ?: return null, if(match.groupValues[4].isEmpty()) Int.MAX_VALUE else match.groupValues[4].toIntOrNull() ?: return null)
        }
        val a = parts(candidate) ?: return false; val b = parts(current) ?: return false
        for(i in a.indices) if(a[i] != b[i]) return a[i] > b[i]
        return false
    }
}
