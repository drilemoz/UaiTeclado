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

    private data class Entry(val word: String, val folded: String, val rank: Int)
    // Built once; matching prefixes occupy a contiguous range in this index.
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
        val index = ranked.mapIndexed { rank, word -> Entry(word, fold(word), rank) }.sortedBy { it.folded }
        synchronized(this) { dictionary = index; cache.clear() }
        return index.size
    }

    @Synchronized internal fun resetFrequencyDictionaryForTest() {
        dictionary = fallbackDictionary
        cache.clear()
    }
    private const val CACHE_LIMIT = 128
    private val cache = object : LinkedHashMap<String, List<String>>(CACHE_LIMIT, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<String>>?): Boolean = size > CACHE_LIMIT
    }

    @Synchronized fun clearSuggestionCache() = cache.clear()

    private fun lowerBound(prefix: String): Int {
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

    // One edit (insertion, deletion, substitution or adjacent transposition).
    // Probe only exact normalized forms in the existing sorted index, no full scan,
    // no extra index and no unbounded recursive edit-distance search.
    private fun nearbyWords(normalized: String, limit: Int): List<String> {
        if (limit <= 0 || normalized.length !in 4..MAX_EDIT_LENGTH ||
            normalized.any { it !in 'a'..'z' }) return emptyList()
        val best = ArrayList<Entry>(limit)
        fun probe(candidate: String) {
            if (candidate == normalized) return
            var i = lowerBound(candidate)
            while (i < dictionary.size && dictionary[i].folded == candidate) {
                val entry = dictionary[i++]
                val duplicate = best.indexOfFirst { it.folded == entry.folded }
                if (duplicate >= 0) {
                    if (best[duplicate].rank <= entry.rank) continue
                    best.removeAt(duplicate)
                }
                val insertion = best.indexOfFirst { it.rank > entry.rank }.let { if (it < 0) best.size else it }
                if (insertion < limit) {
                    best.add(insertion, entry)
                    if (best.size > limit) best.removeAt(best.lastIndex)
                }
            }
        }
        for (i in normalized.indices) {
            val left = normalized.substring(0, i)
            val right = normalized.substring(i + 1)
            if (i == 0 || normalized[i] != normalized[i - 1]) probe(left + right)
            if (i + 1 < normalized.length && normalized[i] != normalized[i + 1]) {
                probe(left + normalized[i + 1] + normalized[i] + normalized.substring(i + 2))
            }
            for (c in ALPHABET) if (c != normalized[i]) probe(left + c + right)
        }
        for (i in 0..normalized.length) {
            val left = normalized.substring(0, i)
            val right = normalized.substring(i)
            for (c in ALPHABET) if (i == 0 || c != normalized[i - 1]) probe(left + c + right)
        }
        return best.map { it.word }
    }

    @Synchronized fun suggestions(prefix: String): List<String> {
        if (prefix.isBlank()) return listOf("Eu", "Olá", "Tudo")
        if (prefix.length > 32) return listOf(prefix)
        cache[prefix]?.let { return it }
        val p = prefix.lowercase(locale)
        val normalized = fold(p)
        if (normalized.isEmpty()) return listOf(prefix)
        var first: Entry? = null
        var second: Entry? = null
        var knownWord = false
        fun score(e: Entry): Int = when {
            e.folded == normalized -> 0
            e.word.startsWith(p) -> 1
            else -> 2
        }
        fun better(e: Entry, other: Entry?): Boolean = other == null ||
            score(e) < score(other) || (score(e) == score(other) && e.rank < other.rank)
        var i = lowerBound(normalized)
        while (i < dictionary.size) {
            val entry = dictionary[i++]
            if (!entry.folded.startsWith(normalized)) break
            if (entry.folded == normalized) knownWord = true
            if (entry.word == p) continue
            if (better(entry, first)) { second = first; first = entry }
            else if (better(entry, second)) second = entry
        }
        val options = LinkedHashSet<String>(2)
        val editorial = commonCorrections[p] ?: commonCorrections[normalized]
        if (editorial != null && editorial != p) options.add(editorial)
        listOfNotNull(first, second).forEach { if (options.size < 2) options.add(it.word) }
        // Keep ordinary completions and accent corrections ahead of fuzzy guesses.
        if (!knownWord && options.size < 2) {
            nearbyWords(normalized, 2).forEach { if (options.size < 2 && it != p) options.add(it) }
        }
        val uppercase = prefix.length > 1 && prefix.all { it.isUpperCase() }
        val result = listOf(prefix) + options.map { word ->
            when {
                uppercase -> word.uppercase(locale)
                prefix.first().isUpperCase() -> word.replaceFirstChar(Char::uppercaseChar)
                else -> word
            }
        }.filter { it != prefix }.distinct()
        cache[prefix] = result
        return result
    }

    // Only the current editor suffix is used; no phrase history or user learning.
    data class SuggestionContext(val prefix: String, val previous: List<String>)
    private val previousPattern = Regex("""(?<![\p{L}\p{M}\p{N}])(?:[\p{L}\p{M}]+[ \t]+){1,2}\z""")
    private val contextualWords = mapOf(
        "bom" to listOf("dia", "trabalho", "demais"),
        "boa" to listOf("tarde", "noite", "sorte"),
        "como" to listOf("você", "assim", "está"),
        "como você" to listOf("está", "sabe", "conseguiu"),
        "você" to listOf("está", "pode", "quer"),
        "eu" to listOf("estou", "quero", "preciso"),
        "eu preciso" to listOf("de", "fazer", "comprar"),
        "preciso" to listOf("de", "fazer", "comprar"),
        "muito" to listOf("obrigado", "bem", "tempo"),
        "tudo" to listOf("bem", "certo", "pronto"),
        "por" to listOf("favor", "isso", "que"),
        "com" to listOf("certeza", "você", "isso"),
        "até" to listOf("amanhã", "logo", "mais"),
        "não" to listOf("sei", "quero", "consigo"),
        "não sei" to listOf("se", "como", "onde"),
        "estou" to listOf("bem", "aqui", "indo"),
        "vou" to listOf("fazer", "ver", "lá"),
        "vamos" to listOf("lá", "fazer", "continuar"),
        "quero" to listOf("saber", "fazer", "comprar"),
        "a gente" to listOf("vai", "pode", "precisa"),
        "já" to listOf("estou", "sei", "fiz"),
        "me" to listOf("ajuda", "avise", "diga"),
        "de" to listOf("novo", "acordo", "manhã"),
        "um" to listOf("pouco", "dia", "exemplo"),
        "uma" to listOf("vez", "coisa", "ideia"),
        "obrigado" to listOf("pela", "por", "mesmo"),
        "muito obrigado" to listOf("pela", "por", "mesmo"),
        "boa noite" to listOf("para", "amigo", "pessoal"),
        "bom dia" to listOf("para", "pessoal", "amigo"),
        "por favor" to listOf("me", "envie", "confirme"),
        "tudo bem" to listOf("com", "por", "aqui"),
        "pode" to listOf("ser", "fazer", "enviar"),
        "tem" to listOf("que", "como", "certeza"),
        "qual" to listOf("é", "seria", "o"),
        "onde" to listOf("fica", "está", "você"),
        "quando" to listOf("você", "chegar", "for"),
        "se" to listOf("você", "for", "puder"),
        "isso" to listOf("é", "mesmo", "funciona"),
        "o que" to listOf("é", "você", "aconteceu"),
        "que" to listOf("bom", "tal", "isso"),
        "vou fazer" to listOf("isso", "agora", "amanhã"),
        "está" to listOf("bem", "certo", "funcionando"),
        "mais" to listOf("uma", "tarde", "tempo"),
        "agora" to listOf("vou", "sim", "não"),
        "enviar" to listOf("a", "o", "uma"),
        "atualizar" to listOf("o", "a", "agora"),
        "baixar" to listOf("o", "a", "arquivo"),
        "funciona" to listOf("bem", "assim", "normalmente")
    )

    fun suggestionContext(before: String, requestedLength: Int = 96): SuggestionContext? {
        val prefix = editablePrefix(before, requestedLength) ?: return null
        val prior = before.dropLast(prefix.length)
        val match = previousPattern.find(prior)
        val previous = if (match == null) emptyList() else {
            val tokens = match.value.trim().split(Regex("[ \t]+"))
            // The first token may have been cut by the editor's length limit.
            val complete = if (before.length >= requestedLength && match.range.first == 0) tokens.drop(1) else tokens
            complete.filter { it.length <= 32 }.map { java.text.Normalizer.normalize(it.lowercase(locale), java.text.Normalizer.Form.NFC) }
        }
        return SuggestionContext(prefix, previous)
    }

    fun suggestions(context: SuggestionContext): List<String> {
        val prefix = context.prefix
        val previous = context.previous.takeLast(2)
        val predictions = contextualWords[previous.joinToString(" ")] ?: contextualWords[previous.lastOrNull()] ?: emptyList()
        if (prefix.isEmpty()) return if (predictions.isEmpty()) suggestions(prefix) else predictions.take(3)
        val base = suggestions(prefix)
        if (predictions.isEmpty() || prefix.length > 32) return base
        val normalized = fold(prefix)
        val lower = prefix.lowercase(locale)
        val editorial = commonCorrections[lower] ?: commonCorrections[normalized]
        val options = LinkedHashSet<String>()
        // Keep explicit spelling and accent corrections ahead of contextual completions.
        base.drop(1).filter { fold(it) == normalized || (editorial != null && it.equals(editorial, ignoreCase = true)) }.forEach { options.add(it) }
        for (word in predictions) if (fold(word).startsWith(normalized)) {
            val cased = when {
                prefix.length > 1 && prefix.all { it.isUpperCase() } -> word.uppercase(locale)
                prefix.first().isUpperCase() -> word.replaceFirstChar(Char::uppercaseChar)
                else -> word
            }
            if (cased != prefix) options.add(cased)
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
