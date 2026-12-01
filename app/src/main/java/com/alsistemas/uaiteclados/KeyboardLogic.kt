package com.alsistemas.uaiteclados

object KeyboardLogic {
    val letters = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    val accents = mapOf('a' to "áàâãä", 'e' to "éèêë", 'i' to "íìîï", 'o' to "óòôõö", 'u' to "úùûü", 'c' to "ç", 'n' to "ñ", 's' to "ß", 'y' to "ýÿ")
    private val words = "a agora ainda algo amanhã amor aqui assim até bem boa boas bom bons Brasil casa certo claro com como coisa dia dias demais depois de desde do dos dúvida ela ele eles em então era essa esse esta está estamos estou eu fala fazer feliz fica foi gente gosto grande hoje hora isso já lá legal mais mas melhor mesmo meu minha muito nada não nós noite novo obrigado obrigada oi olá onde ontem opa outra outro para pela pelo pessoas pode podemos pois por porque posso pouco preciso quando que quem quero sei sem sempre ser seu sim sobre só também tarde tempo tem tenho tentar tudo um uma vai vamos ver verdade vida você vocês vou".split(' ')
    fun suggestions(prefix: String): List<String> {
        if (prefix.isBlank()) return listOf("Eu", "Olá", "Tudo")
        val p = prefix.lowercase()
        val matches = words.filter { it.startsWith(p) && it != p }.take(2)
        return (listOf(prefix) + matches).map { if (prefix.first().isUpperCase()) it.replaceFirstChar(Char::uppercaseChar) else it }
    }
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
