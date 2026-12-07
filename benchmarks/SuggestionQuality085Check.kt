package alsistemas.uaiteclado

import java.io.File

fun main() {
    val model = EditorialBigramIndex(linkedMapOf("eu preciso de" to listOf("água", "tempo", "ajuda", "paz"),
        "preciso de" to listOf("ajuda", "dinheiro"), "de" to listOf("novo", "tempo")))
    val prev = listOf("eu", "preciso", "de")
    check(model.predict(prev, "") == listOf("água", "tempo", "ajuda"))
    check(model.expandedNext(prev) == listOf("água", "tempo", "ajuda", "paz", "dinheiro", "novo"))
    check(model.expandedNext(emptyList()).isEmpty())
    check(model.predict(prev, "á") == listOf("água"))
    val learned = PersonalContext()
    val ctx = KeyboardLogic.SuggestionContext("", listOf("energia"))
    val base = listOf("limpa", "renovável", "elétrica")
    for (word in listOf("solar", "barata", "verde")) repeat(3) { learned.observe("energia", word) { true } }
    check(learned.index().rank(ctx, base, emptyList()) { true } == listOf("barata", "limpa", "renovável"))
    repeat(2) { learned.observe("energia", "solar") { true } }
    check(learned.index().rank(ctx, base, emptyList()) { true } == listOf("solar", "limpa", "renovável"))
    repeat(2) { learned.observe("energia", "verde") { true } }
    check(learned.index().rank(ctx, base, emptyList()) { true } == listOf("solar", "verde", "limpa"))
    check(learned.index().rank(ctx.copy(personalOnly = true), base, emptyList()) { true } == base)
    val root = File("app/src/main/assets")
    check(BundledLexicons.ensure { File(root, it).reader(Charsets.UTF_8) } > 0)
    fun request(c: KeyboardLogic.SuggestionContext, memory: PhraseMemory.Index? = null, personal: PersonalDictionaryLogic.SuggestionIndex? = null) =
        SuggestionRequest(c, KeyboardLogic.suggestionCacheEpoch(), personal, null, null, null, memory)
    val context = KeyboardLogic.suggestionContext("eu preciso de ")!!
    val result = SuggestionPipeline.compute(request(context))
    check(result.words == KeyboardLogic.suggestions(context))
    check((result.words + result.extra).distinct() == result.words + result.extra)
    check(result.words.size <= 3 && result.words.size + result.extra.size <= 13)
    check(result.extra.any { it in ContextWords.expandedNext(context.previous) })
    val memory = PhraseMemory().apply { restore("vou comprar bateria\t4\nvou comprar bicicleta\t3\nvou comprar pão\t3") }
    val withPhrases = KeyboardLogic.suggestionContext("vou comprar ")!!.copy(phrase = PhraseMemory.Query(listOf("vou", "comprar"), ""))
    val normal = SuggestionPipeline.compute(request(withPhrases))
    val personalized = SuggestionPipeline.compute(request(withPhrases, memory.index()))
    check(personalized.words.any { it in normal.words })
    check("bateria" in personalized.words)
    check("bicicleta" in personalized.words + personalized.extra)
    check("pão" in personalized.words + personalized.extra)
    check(personalized.automatic.isEmpty())
    try {
        KeyboardLogic.installFrequencyDictionary("abacate\t90000\n".reader(), 1)
        val typo = KeyboardLogic.SuggestionContext("abacste", emptyList())
        val baseline = SuggestionPipeline.compute(request(typo))
        check(baseline.automatic == listOf("abacate"))
        val personal = PersonalDictionaryLogic().apply { add("abacstex"); add("abacstessa") }.suggestionIndex()
        val hidden = SuggestionPipeline.compute(request(typo, personal = personal))
        check("abacate" !in hidden.words)
        check(hidden.automatic.isEmpty())
    } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    println("21 verificações de classificação aprovadas")
}
