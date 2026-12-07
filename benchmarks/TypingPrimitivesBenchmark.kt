package alsistemas.uaiteclado

/** JVM-only synthetic comparison; run with the same parameters and assets per version. */
fun main() {
    val words = listOf("teclado", "TECLADO", "proximo", "próximo", "A\u0301GUA", "coração", "ABC-123", "disponibilidade", "Olá", "mensagem", "👍🏽", "São João")
    val pairs = listOf("teclado" to "tecaldo", "pesssoa" to "pessoa", "celular" to "celula", "corrigir" to "corrigirr", "abcdef" to "uvwxyz", "mensagem" to "mensgaem", "teste" to "testa", "abc" to "abc", "abc" to "ábc", "disponibilidade" to "disponibilidada")
    fun measure(name: String, size: Int, op: (Int) -> Int) {
        var hash = 0
        val times = LongArray(7)
        repeat(11) { round ->
            var sum = 0
            val start = System.nanoTime()
            repeat(200000) { i -> sum += op(i % size) }
            val elapsed = System.nanoTime() - start
            if (round >= 4) times[round - 4] = elapsed
            hash = sum
        }
        println("$name: ${times.sorted()[3] / 200000.0} ns/op; checksum=$hash")
    }
    measure("fold/case", words.size) { val s = words[it]; WordForms.fold(s).hashCode() + if (WordForms.allUppercase(s)) 1 else 0 }
    measure("oneCloseEdit", pairs.size) { val p = pairs[it]; if (SpellingSearch.oneCloseEdit(p.first,p.second)) 1 else 0 }
}
