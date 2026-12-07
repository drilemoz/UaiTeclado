package alsistemas.uaiteclado

/** Curated offline catalog. Strings are complete Unicode sequences, never individual UTF-16 units. */
internal object EmojiCatalog {
    data class Entry(val glyph: String, val words: String)
    data class Group(val name: String, val icon: String, val entries: List<Entry>)
    private fun group(name: String, icon: String, raw: String) = Group(name, icon, raw.trim().split('|').map {
        val (glyph, words) = it.trim().split(' ', limit = 2); Entry(glyph, words)
    })
    val groups = listOf(
        group("Carinhas", "😀", """😀 feliz sorriso | 😃 alegre | 😄 sorrindo | 😁 dentes | 😆 risada | 😅 suor alívio | 😂 rir lágrimas kkk | 🤣 gargalhada kkk | 🙂 sorriso | 🙃 invertido | 😉 piscada | 😊 contente | 😇 anjo | 🥰 amor carinho | 😍 apaixonado | 🤩 estrelas | 😘 beijo | 😗 beijo | 😚 beijo | 😋 delicioso | 😛 língua | 😜 brincadeira | 🤪 louco | 😝 língua | 🤑 dinheiro | 🤗 abraço | 🤭 segredo | 🫢 surpresa | 🤫 silêncio | 🤔 pensar dúvida | 🫡 saudação | 🤐 fechado | 🤨 suspeita | 😐 neutro | 😑 sem expressão | 😶 silêncio | 😏 malícia | 😒 tédio | 🙄 revirar olhos | 😬 nervoso | 😴 dormir sono | 😪 sono | 🤤 baba | 😷 máscara | 🤒 febre | 🤕 ferido | 🤢 enjoo | 🤮 vômito | 🤧 espirro | 🥵 calor | 🥶 frio | 🥴 tonto | 😵 confuso | 🤯 choque | 🤠 cowboy | 🥳 festa parabéns aniversário | 😎 óculos legal | 🤓 nerd | 🧐 investigar | 😕 confuso | 😟 preocupado | 🙁 triste | ☹️ triste | 😮 surpresa | 😯 espanto | 😲 chocado | 😳 vergonha | 🥺 pedir | 😢 triste chorar | 😭 choro tristeza | 😱 medo | 😖 dor | 😣 esforço | 😞 decepcionado triste | 😓 suor | 😩 cansado | 😫 exausto | 😤 irritado | 😡 raiva | 😠 bravo | 🤬 palavrão | 😈 diabinho | 💀 caveira | 💩 cocô | 🤡 palhaço | 👻 fantasma | 👽 alien | 🤖 robô inteligência artificial"""),
        group("Pessoas", "👋", """👋 oi tchau mão | 🤚 mão | 🖐️ mão aberta | ✋ pare | 🖖 vulcano | 👌 perfeito ok | 🤌 dedos | 🤏 pequeno | ✌️ paz vitória | 🤞 sorte | 🤟 amor | 🤘 rock | 🤙 telefone | 👈 esquerda | 👉 direita | 👆 cima | 👇 baixo | ☝️ atenção | 👍 gostei sim | 👎 não ruim | ✊ punho | 👊 soco | 👏 aplausos parabéns | 🙌 comemorar | 👐 mãos abertas | 🤲 oferecer | 🤝 acordo | 🙏 oração obrigado gratidão | ✍️ escrever | 💪 força | 🦵 perna | 🦶 pé | 👀 olhos | 👁️ olho | 👂 ouvido | 👃 nariz | 🧠 cérebro | 🫀 coração órgão | 👶 bebê | 🧒 criança | 👦 menino | 👧 menina | 🧑 pessoa | 👨 homem | 👩 mulher | 👴 idoso | 👵 idosa | 🙋 perguntar | 🤦 facepalm | 🤷 dúvida | 🧑‍💻 programador tecnologia | 🧑‍🔧 mecânico | 🧑‍🚀 astronauta espaço | 👨‍👩‍👧 família | 🧑‍🤝‍🧑 amigos | 🚶 caminhar | 🏃 correr | 🚴 bicicleta ciclismo | 🧘 meditação"""),
        group("Natureza", "🐶", """🐶 cachorro cão | 🐱 gato | 🐭 rato | 🐹 hamster | 🐰 coelho | 🦊 raposa | 🐻 urso | 🐼 panda | 🐨 coala | 🐯 tigre | 🦁 leão | 🐮 vaca | 🐷 porco | 🐸 sapo | 🐵 macaco | 🐔 galinha | 🐣 pintinho | 🐦 pássaro | 🦜 arara papagaio | 🦆 pato | 🦉 coruja | 🦋 borboleta | 🐝 abelha | 🐞 joaninha | 🪳 barata | 🦟 mosquito | 🐢 tartaruga | 🐍 cobra | 🦎 lagarto | 🐙 polvo | 🐠 peixe | 🐬 golfinho | 🐳 baleia | 🦈 tubarão | 🐎 cavalo | 🐘 elefante | 🌱 planta | 🌲 árvore | 🌴 palmeira | 🌵 cacto | 🌷 tulipa | 🌹 rosa flor | 🌻 girassol | 🌺 flor | 🍀 sorte | 🍃 folhas | 🍂 outono | 🌍 terra planeta | 🌙 lua noite | ☀️ sol solar dia | ⭐ estrela | 🌈 arco íris | ☁️ nuvem | 🌧️ chuva | ⛈️ tempestade | ⚡ raio | ❄️ neve | 🔥 fogo quente | 💧 água | 🌊 onda mar"""),
        group("Comida", "🍔", """🍎 maçã | 🍐 pera | 🍊 laranja | 🍋 limão | 🍌 banana | 🍉 melancia | 🍇 uva | 🍓 morango | 🍒 cereja | 🍍 abacaxi | 🥭 manga | 🥑 abacate | 🍅 tomate | 🥕 cenoura | 🌽 milho | 🥔 batata | 🧅 cebola | 🧄 alho | 🍞 pão | 🧀 queijo | 🥚 ovo | 🍳 cozinhar | 🥓 bacon | 🍗 frango | 🥩 carne | 🍔 hambúrguer | 🍟 fritas | 🍕 pizza | 🌭 cachorro quente | 🥪 sanduíche | 🌮 taco | 🍚 arroz | 🍝 macarrão | 🍜 sopa | 🍣 sushi | 🍤 camarão | 🍦 sorvete | 🍩 rosquinha | 🍪 biscoito | 🎂 bolo aniversário | 🍰 bolo | 🍫 chocolate | 🍬 doce | 🍿 pipoca | ☕ café | 🍵 chá | 🥛 leite | 🧃 suco | 🥤 bebida | 🍺 cerveja | 🍷 vinho | 🍴 talheres"""),
        group("Objetos", "💡", """🚗 carro | 🚕 táxi | 🚌 ônibus | 🚚 caminhão | 🚲 bicicleta bike | 🛵 moto | 🚆 trem | ✈️ avião | 🚀 foguete espaço | 🛸 ovni | ⛵ barco | 🏕️ acampamento barraca | 🏠 casa | 🏖️ praia | ⛰️ montanha | 🗺️ mapa | 🧭 bússola | ⏰ relógio | 📱 celular smartphone | 💻 computador notebook | ⌨️ teclado | 🖥️ computador | 🖱️ mouse | 🔋 bateria | 🔌 energia tomada | 💡 lâmpada ideia | 🔦 lanterna | 📷 câmera foto | 🎥 vídeo | 📺 televisão | 🎧 fone | 🎮 game jogo | 🎲 dado | ⚽ futebol | 🏀 basquete | 🏆 troféu vitória | 🎯 alvo | 🎁 presente | 🎈 balão | 🎉 festa parabéns | 🎊 confete | 🎵 música | 📚 livros | 📖 leitura | ✏️ lápis | 📝 nota | 📋 clipboard | 📎 clipe | 🔒 cadeado | 🔑 chave | 🔧 ferramenta | 🔨 martelo | ⚙️ engrenagem ajuste | 🧰 ferramentas | 🪛 chave de fenda | 🧲 ímã | 🧪 ciência | 🔬 microscópio | 🔭 telescópio | 💊 remédio | 🩹 curativo | 💰 dinheiro | 💳 cartão | 🛒 compras | 📦 pacote | ✉️ email | 📅 calendário | 🔔 sino"""),
        group("Símbolos", "❤️", """❤️ coração amor vermelho | 🧡 coração laranja | 💛 coração amarelo | 💚 coração verde | 💙 coração azul | 💜 coração roxo | 🖤 coração preto | 🤍 coração branco | 🤎 coração marrom | 💔 coração partido | ❤️‍🔥 amor fogo | 💕 corações | 💖 amor brilho | 💗 amor | 💓 coração | 💞 amor | 💯 cem perfeito | ✅ certo confirmado | ❌ erro não | ❎ cancelar | ⚠️ alerta | 🚫 proibido | ❓ pergunta | ❗ exclamação | ➕ mais | ➖ menos | ➡️ direita | ⬅️ esquerda | ⬆️ cima | ⬇️ baixo | 🔄 repetir | ♻️ reciclagem | ♾️ infinito | ☮️ paz | ✨ brilho | 💥 explosão | 💬 conversa | 💭 pensamento | 💤 dormir | 🎶 música | 🔴 vermelho | 🟢 verde | 🔵 azul | 🟡 amarelo | ⚪ branco | ⚫ preto | #️⃣ hashtag | 1️⃣ um"""),
        group("Bandeiras", "🇧🇷", """🇧🇷 brasil | 🇵🇹 portugal | 🇺🇸 estados unidos eua | 🇦🇷 argentina | 🇺🇾 uruguai | 🇨🇱 chile | 🇵🇾 paraguai | 🇧🇴 bolívia | 🇵🇪 peru | 🇨🇴 colômbia | 🇲🇽 méxico | 🇨🇦 canadá | 🇬🇧 reino unido | 🇫🇷 frança | 🇩🇪 alemanha | 🇮🇹 itália | 🇪🇸 espanha | 🇯🇵 japão | 🇨🇳 china | 🇮🇳 índia | 🇦🇺 austrália | 🇿🇦 áfrica do sul | 🇰🇷 coreia do sul | 🇺🇦 ucrânia | 🇪🇺 união europeia | 🏳️ branca paz | 🏴 preta | 🏁 corrida | 🏳️‍🌈 arco íris orgulho"""),
        group("Emoticons", ":)", """:) feliz sorriso | :D risada | ;) piscada | :( triste | :P língua | :O surpresa | <3 coração amor | ¯\_(ツ)_/¯ dúvida | (•‿•) feliz | (ಠ_ಠ) sério | (╯°□°)╯︵┻━┻ raiva | (づ｡◕‿‿◕｡)づ abraço | :-) sorriso feliz | :-D risada feliz | ;-) piscada | :-( triste | :-P língua brincadeira | :-O surpresa | XD gargalhada risada kkk | xD risada | :3 fofo gato | :* beijo | :-* beijo | B) óculos legal | 8-) óculos legal | :/ dúvida | :-/ dúvida | >.< vergonha | >_< irritado | T_T choro triste | ^_^ feliz sorriso | ^.^ feliz fofo | o_O surpresa confuso | O_O espanto | (¬_¬) desconfiado | (＾▽＾) alegre sorriso | (≧▽≦) risada alegria | (´｡•ᵕ•｡`) carinho fofo | (｡♥‿♥｡) amor apaixonado | (っ˘з(˘⌣˘) beijo carinho | (っ˘ω˘ς) abraço carinho | (ಥ_ಥ) choro tristeza | (；一_一) tédio | (ง’̀-’́)ง força bravo | ヽ(・∀・)ﾉ festa comemorar | ʕ•ᴥ•ʔ urso fofo | (=^･ω･^=) gato fofo | (◕‿◕) feliz carinho""")
    )
    val all = groups.flatMap { it.entries }
    private val tones = listOf("🏻", "🏼", "🏽", "🏾", "🏿")
    private val toneBases = setOf("👋","🤚","🖐️","✋","🖖","👌","🤌","🤏","✌️","🤞","🤟","🤘","🤙","👈","👉","👆","👇","☝️","👍","👎","✊","👊","👏","🙌","👐","🤲","🙏","✍️","💪","🦵","🦶","👂","👃","👶","🧒","👦","👧","🧑","👨","👩","👴","👵","🙋","🤦","🤷","🚶","🏃","🚴","🧘","🧑‍💻","🧑‍🔧","🧑‍🚀")
    private val alternatives = mapOf("🧑‍💻" to listOf("👩‍💻","👨‍💻"), "🧑‍🚀" to listOf("👩‍🚀","👨‍🚀"), "🧑‍🔧" to listOf("👩‍🔧","👨‍🔧"), "👨‍👩‍👧" to listOf("👨‍👩‍👦","👨‍👩‍👧‍👦","👩‍👩‍👧","👨‍👨‍👦"), "🚴" to listOf("🚴‍♀️","🚴‍♂️"), "🏃" to listOf("🏃‍♀️","🏃‍♂️"))
    fun variants(glyph: String): List<String> = (if (glyph in toneBases) tones.map { tone ->
        val first = Character.charCount(glyph.codePointAt(0)); glyph.take(first) + tone + glyph.drop(first).removePrefix("\uFE0F")
    } else emptyList()) + alternatives[glyph].orEmpty()
    private val entriesByGlyph by lazy { all.associateBy { it.glyph } }
    private val baseByVariant by lazy {
        all.flatMap { entry -> variants(entry.glyph).map { it to entry.glyph } }.toMap()
    }
    fun base(glyph: String): String = baseByVariant[glyph] ?: glyph
    fun valid(glyph: String) = glyph in entriesByGlyph || glyph in baseByVariant
    fun description(glyph: String): String = entriesByGlyph[base(glyph)]?.words ?: glyph
    private val textGlyphs by lazy { groups.last().entries.map { it.glyph }.toSet() }
    fun isText(glyph: String) = glyph in textGlyphs
    /** Include the unmodified glyph so recent/favorite variants can be changed or reset. */
    fun choices(glyph: String): List<String> {
        val original = base(glyph)
        val options = variants(original)
        return if (options.isEmpty()) emptyList() else (listOf(original) + options).distinct()
    }
    private val spaces = Regex("\\s+")
    private val aliases = mapOf("celular" to "telefone android", "cachorro" to "dog", "bicicleta" to "bike", "coração" to "heart", "robô" to "robot ia", "teclado" to "keyboard", "fogo" to "fire")
    private data class SearchEntry(val entry: Entry, val words: List<String>, val aliases: List<String>)
    private val searchable by lazy { all.map { entry ->
        val words = WordForms.fold(entry.words).split(spaces)
        val extra = aliases.entries.filter { WordForms.fold(it.key) in words }.flatMap { WordForms.fold(it.value).split(spaces) }
        SearchEntry(entry, words, if (isText(entry.glyph)) extra + listOf("emoticon", "emoticons", "kaomoji", "texto") else extra)
    } }
    fun search(query: String): List<Entry> {
        val raw = query.trim()
        if (raw.isEmpty()) return emptyList()
        if (valid(raw)) return listOf(Entry(raw, description(raw)))
        val terms = WordForms.fold(raw).split(spaces).filter { it.isNotEmpty() }.distinct()
        if (terms.isEmpty()) return emptyList()
        return searchable.mapNotNull { item ->
            var score = 0
            for (term in terms) {
                score += when {
                    term in item.words -> 0
                    item.words.any { it.startsWith(term) } -> 1
                    term in item.aliases -> 2
                    item.aliases.any { it.startsWith(term) } -> 3
                    term.length >= 3 && item.words.any { term in it } -> 4
                    else -> return@mapNotNull null
                }
            }
            item.entry to score
        }.sortedBy { it.second }.map { it.first }
    }
    fun contextual(word: String): List<String> = when(WordForms.fold(word.trim())) {
        "parabens", "aniversario", "festa" -> listOf("🎉","🥳","👏","🎂")
        "amor", "amo", "beijo" -> listOf("❤️","🥰","😘","😍")
        "triste", "chorar", "saudade" -> listOf("😢","😞","💔")
        "feliz", "alegre", "kkk", "haha" -> listOf("😂","😊","🤣")
        "obrigado", "obrigada", "gratidao" -> listOf("🙏","❤️","👍")
        "bike", "bicicleta", "pedalar" -> listOf("🚲","🚴")
        "fogo", "quente" -> listOf("🔥","🥵")
        else -> emptyList()
    }
    val defaults = listOf("😂","❤️","👍","🤔","🙏","🔥","😭","👀")
    fun record(history: List<String>, glyph: String, max: Int = 48) = (listOf(glyph) + history.filter { it != glyph }).filter(::valid).take(max)
}
