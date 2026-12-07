package alsistemas.uaiteclado

/** Isolated JVM checks; run with the production AdaptiveTouch source. */
fun main() {
    val model = AdaptiveTouch()
    fun evidence(target: AdaptiveTouch = model): AdaptiveTouch.Evidence? {
        target.clearWord()
        "texte".forEachIndexed { i, c -> target.append(AdaptiveTouch.Tap(c, if (i == 2) TouchGeometry.Hint('s', false) else null), i, i + 1) }
        return target.evidence("texte", 5, true)
    }
    check(model.observe(evidence(), "teste"))
    check(model.observe(evidence(), "teste"))
    val stored = model.encode()
    check(stored == "UAI-TOUCH-1\nxs\t2\n")
    val restored = AdaptiveTouch()
    check(restored.restore(stored))
    check(restored.evidence("texte", 5, true) == null)
    check(evidence(restored)!!.alternatives.single().priority == 2)
    check(AdaptiveTouch.candidates("texte", evidence(restored), { it == "teste" }, { false }) == listOf("teste"))
    check(restored.evidence("texte", 5, false)!!.alternatives.single().priority == 0)
    check(restored.observe(evidence(restored), "texte"))
    check(evidence(restored)!!.alternatives.single().priority == 1)
    repeat(10) { restored.observe(evidence(restored), "teste") }
    check(evidence(restored)!!.alternatives.single().priority == 4)
    check(!restored.observe(evidence(restored), "teste"))
    for (bad in listOf("bad", stored.dropLast(1), stored + "xs\t3\n", "UAI-TOUCH-1\ntt\t2\n", "UAI-TOUCH-1\nxs\t5\n", "UAI-TOUCH-1\nTz\t2\n", "x".repeat(3401))) {
        check(!restored.restore(bad)); check(restored.encode() == "UAI-TOUCH-1\n")
    }
    check(restored.restore("")); check(restored.restore(restored.encode()))
    check(!restored.observe(AdaptiveTouch.Evidence("abc", listOf(AdaptiveTouch.Alternative(-1, 'z', 4))), "abc"))
    val max = buildString { append("UAI-TOUCH-1\n"); for (a in 'a'..'z') for (b in 'a'..'z') if (a != b) append("$a$b\t4\n") }
    check(restored.restore(max)); check(restored.encode() == max)
    println("31 verificações aprovadas (incluindo 7 perfis inválidos e perfil máximo)")
}
