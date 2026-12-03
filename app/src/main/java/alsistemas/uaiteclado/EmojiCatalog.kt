package alsistemas.uaiteclado

import java.text.Normalizer
import java.util.Locale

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
        group("Texto", ":)", """:) feliz sorriso | :D risada | ;) piscada | :( triste | :P língua | :O surpresa | <3 coração amor | ¯\_(ツ)_/¯ dúvida | (•‿•) feliz | (ಠ_ಠ) sério | (╯°□°)╯︵┻━┻ raiva | (づ｡◕‿‿◕｡)づ abraço""")
    )
    val all = groups.flatMap { it.entries }
    private val tones = listOf("🏻", "🏼", "🏽", "🏾", "🏿")
    private val toneBases = setOf("👋","🤚","🖐️","✋","🖖","👌","🤌","🤏","✌️","🤞","🤟","🤘","🤙","👈","👉","👆","👇","☝️","👍","👎","✊","👊","👏","🙌","👐","🤲","🙏","✍️","💪","🦵","🦶","👂","👃","👶","🧒","👦","👧","🧑","👨","👩","👴","👵","🙋","🤦","🤷","🚶","🏃","🚴","🧘","🧑‍💻","🧑‍🔧","🧑‍🚀")
    private val alternatives = mapOf("🧑‍💻" to listOf("👩‍💻","👨‍💻"), "🧑‍🚀" to listOf("👩‍🚀","👨‍🚀"), "🧑‍🔧" to listOf("👩‍🔧","👨‍🔧"), "👨‍👩‍👧" to listOf("👨‍👩‍👦","👨‍👩‍👧‍👦","👩‍👩‍👧","👨‍👨‍👦"), "🚴" to listOf("🚴‍♀️","🚴‍♂️"), "🏃" to listOf("🏃‍♀️","🏃‍♂️"))
    fun variants(glyph: String): List<String> = (if (glyph in toneBases) tones.map { tone ->
        val first = Character.charCount(glyph.codePointAt(0)); glyph.take(first) + tone + glyph.drop(first).removePrefix("\uFE0F")
    } else emptyList()) + alternatives[glyph].orEmpty()
    private val known by lazy { all.flatMap { listOf(it.glyph) + variants(it.glyph) }.toHashSet() }
    fun valid(glyph: String) = glyph in known
    private fun normalize(text: String) = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
    private val searchable by lazy { all.map { it to normalize(it.words) } }
    fun search(query: String): List<Entry> {
        val terms = normalize(query.trim()).split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (terms.isEmpty()) return emptyList()
        return searchable.filter { (_, words) -> terms.all { it in words } }.map { it.first }
    }
    fun contextual(word: String): List<String> = when(normalize(word.trim())) {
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
