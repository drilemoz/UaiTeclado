package alsistemas.uaiteclado
fun main() {
    val raw = "vou comprar bateria\t3\nvou comprar bicicleta\t3"
    val encoded = PhraseArchive.encode(raw)
    check(PhraseArchive.decode(encoded) == raw)
    check(PhraseArchive.read(encoded.byteInputStream()) == raw)
    check(PhraseArchive.decode(PhraseArchive.encode("")) == "")
    check(PhraseArchive.decode(encoded.dropLast(1)) == null)
    check(PhraseArchive.decode(encoded.replace("bateria\t3", "bateria\t31")) == null)
    check(PhraseArchive.decode(encoded.replace("bicicleta", "bateria")) == null)
    check(PhraseArchive.decode(encoded.replace("bicicleta", "senha")) == null)
    check(PhraseArchive.decode(encoded.replace("bicicleta", "123")) == null)
    check(PhraseArchive.encode("vou comprar 123\t3") == PhraseArchive.encode(""))
    check(PhraseArchive.read(ByteArray(PhraseArchive.MAX_BYTES + 1).inputStream()) == null)
    check(PhraseArchive.read(byteArrayOf(0xc3.toByte(),0x28).inputStream()) == null)
    val legacy = LearningArchive.Data("bicicleta\t7", "andar\tbicicleta\t5", "bicicelta\tbicicleta\t3")
    check(LearningArchive.read(LearningArchive.encode(legacy).byteInputStream()) == legacy)
    val memory = PhraseMemory().apply { restore(raw) }
    val query = PhraseMemory.Query(listOf("vou", "comprar"), "")
    val old = memory.index()
    check(memory.feedback(query,"bateria",listOf("bateria","bicicleta")))
    check(memory.encode() == "vou comprar bateria\t4\nvou comprar bicicleta\t2")
    check(old.suggest(query).contains("bicicleta"))
    check(!memory.index().suggest(query).contains("bicicleta"))
    check(!memory.feedback(PhraseMemory.Query(listOf("outro","contexto"),""),"bateria",listOf("bateria")))
    println("17 verificações aprovadas")
}
