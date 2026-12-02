package com.alsistemas.uaiteclado

/** Public place names, separate from the corpus and automatic spelling evidence. */
internal object CityLexicon {
    private val seed = """
Uberlândia|Uberaba|Iguatama|Arcos|Bambuí|Formiga|Pains|Lagoa da Prata|Divinópolis|Bom Despacho|Piumhi|Doresópolis|São Roque de Minas|São Gotardo|Araxá|Patos de Minas|Patrocínio|Ituiutaba|Frutal|Iturama|Belo Horizonte|Contagem|Betim|Nova Lima|Sete Lagoas|Ouro Preto|Mariana|Sabará|Congonhas|Conselheiro Lafaiete|Barbacena|São João del Rei|Tiradentes|Juiz de Fora|Viçosa|Ubá|Muriaé|Cataguases|Leopoldina|Carangola|Manhuaçu|Governador Valadares|Ipatinga|Timóteo|Coronel Fabriciano|Caratinga|Teófilo Otoni|Montes Claros|Janaúba|Januária|Pirapora|Curvelo|Diamantina|Almenara|Salinas|Unaí|Paracatu|Vazante|João Pinheiro|Passos|Alfenas|Varginha|Três Corações|Lavras|Pouso Alegre|Itajubá|Poços de Caldas|São Lourenço|Caxambu|Carmo do Rio Claro|Guaxupé|Machado|Campo Belo|Oliveira|Cláudio|Itaúna|Pará de Minas|Itapecerica|Luz|Medeiros|Tapiraí|Córrego Danta|Santo Antônio do Monte|Nova Serrana|Carmo do Cajuru|Igaratinga|São Paulo|Rio de Janeiro|Brasília|Salvador|Fortaleza|Manaus|Curitiba|Recife|Goiânia|Belém|Porto Alegre|São Luís|Maceió|Natal|Campo Grande|Teresina|João Pessoa|Aracaju|Cuiabá|Florianópolis|Vitória|Macapá|Rio Branco|Porto Velho|Boa Vista|Palmas|Campinas|Guarulhos|Osasco|Santos|Sorocaba|Ribeirão Preto|São José dos Campos|São Bernardo do Campo|Santo André|Jundiaí|Piracicaba|Bauru|Marília|Presidente Prudente|São José do Rio Preto|Taubaté|Caraguatatuba|Ubatuba|Atibaia|Itu|Botucatu|Limeira|Franca|Araraquara|São Carlos|Niterói|Petrópolis|Teresópolis|Nova Friburgo|Volta Redonda|Resende|Angra dos Reis|Paraty|Cabo Frio|Campos dos Goytacazes|Duque de Caxias|Nova Iguaçu|São Gonçalo|Macaé|Londrina|Maringá|Cascavel|Foz do Iguaçu|Ponta Grossa|Guarapuava|Paranaguá|Apucarana|Joinville|Blumenau|Itajaí|Chapecó|Criciúma|Lages|Balneário Camboriú|Jaraguá do Sul|Tubarão|Caxias do Sul|Pelotas|Santa Maria|Gramado|Canela|Bento Gonçalves|Passo Fundo|Uruguaiana|Bagé|Novo Hamburgo|Canoas|Santana do Livramento|Anápolis|Rio Verde|Jataí|Catalão|Caldas Novas|Luziânia|Formosa|Aparecida de Goiânia|Rondonópolis|Sinop|Sorriso|Tangará da Serra|Barra do Garças|Várzea Grande|Dourados|Corumbá|Três Lagoas|Ponta Porã|Bonito|Araguaína|Gurupi|Porto Nacional|Marabá|Santarém|Altamira|Parauapebas|Castanhal|Ananindeua|Tucuruí|Itaituba|Parintins|Tefé|Itacoatiara|Humaitá|Manacapuru|Cruzeiro do Sul|Ji-Paraná|Ariquemes|Vilhena|Cacoal|Guajará-Mirim|Santana|Oiapoque|Rorainópolis|Feira de Santana|Vitória da Conquista|Ilhéus|Itabuna|Porto Seguro|Barreiras|Juazeiro|Jequié|Alagoinhas|Camaçari|Paulo Afonso|Petrolina|Caruaru|Garanhuns|Olinda|Jaboatão dos Guararapes|Serra Talhada|Arcoverde|Paulista|Campina Grande|Patos|Sousa|Cajazeiras|Guarabira|Mossoró|Caicó|Parnamirim|Currais Novos|Assú|Sobral|Juazeiro do Norte|Crato|Iguatu|Quixadá|Russas|Maracanaú|Caucaia|Parnaíba|Picos|Floriano|Piripiri|Oeiras|Imperatriz|Caxias|Timon|Bacabal|Barreirinhas|Açailândia|Arapiraca|Palmeira dos Índios|Penedo|União dos Palmares|Delmiro Gouveia|Lagarto|Itabaiana|Estância|Propriá|São Cristóvão|Vila Velha|Serra|Cariacica|Guarapari|Linhares|Colatina|São Mateus|Cachoeiro de Itapemirim
    """.trim().split('|')
    internal class Index(names: Collection<String>) {
        private data class Entry(val name: String, val folded: String, val rank: Int)
        private val entries = names.distinct().mapIndexed { i, name -> Entry(name, WordForms.fold(name), i) }
            .sortedBy { it.folded }
        private val exact = entries.filter { !it.name.contains(' ') && !it.name.contains('-') }.map { it.folded }.toHashSet()
        fun contains(word: String) = WordForms.fold(word) in exact
        fun suggest(prefix: String, known: Boolean): List<String> {
            if (prefix.length !in 3..32 || !prefix.all { it.isLetter() || Character.getType(it) == Character.NON_SPACING_MARK.toInt() }) return emptyList()
            val typed = WordForms.canonical(prefix.lowercase(WordForms.locale))
            val folded = WordForms.fold(typed)
            if (folded.length < 3) return emptyList()
            // Common lowercase words keep their linguistic priority; a name can still occupy one alternative.
            if (known && folded.length < 4 && !prefix.first().isUpperCase()) return emptyList()
            var lo = 0; var hi = entries.size
            while (lo < hi) { val mid = (lo + hi) ushr 1; if (entries[mid].folded < folded) lo = mid + 1 else hi = mid }
            var best: Entry? = null
            var i = lo
            while (i < entries.size && entries[i].folded.startsWith(folded)) {
                val e = entries[i++]
                if (!WordForms.preservesTypedAccents(e.name.lowercase(WordForms.locale), typed, folded)) continue
                val rendered = if (WordForms.allUppercase(prefix)) e.name.uppercase(WordForms.locale) else e.name
                if (rendered == prefix) continue
                val old = best
                if (old == null || (e.folded == folded && old.folded != folded) ||
                    ((e.folded == folded) == (old.folded == folded) && e.rank < old.rank)) best = e
            }
            return best?.let { listOf(if (WordForms.allUppercase(prefix)) it.name.uppercase(WordForms.locale) else it.name) }.orEmpty()
        }
    }
    @Volatile private var index = Index(seed)
    fun install(reader: java.io.Reader): Int {
        val names = reader.buffered().useLines { it.take(6001).map(String::trim).filter { name -> name.length in 2..80 && name.all { c -> c.isLetter() || c in " -'’" } }.toList() }
        if (names.size !in 5000..6000 || !names.containsAll(listOf("Uberlândia", "Uberaba", "Iguatama"))) return 0
        index = Index(seed + names)
        return names.size
    }
    fun contains(word: String) = index.contains(word)
    fun suggest(prefix: String, known: Boolean) = index.suggest(prefix, known)
}
