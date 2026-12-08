package alsistemas.uaiteclado

/** Small public catalog; suggestions only, never automatic replacements. */
internal object DeviceCompletions {
    private val models = listOf("Moto G60", "Moto G30", "Moto G40", "Moto G50", "Moto G54", "Moto G84", "Moto G100", "Galaxy A03", "Galaxy A15", "Galaxy A35", "Galaxy S24", "Redmi A3", "Redmi Note 8", "Redmi Note 13", "iPhone 13", "iPhone 15", "iPhone 16")
    private val modelTokens = models.flatMap { it.split(' ') }.filter { it.any(Char::isDigit) && it.any(Char::isLetter) }.map { it.lowercase() }.toSet()
    fun modelPrefix(brand: String?, prefix: String): Boolean = brand != null && prefix.any(Char::isDigit) && models.any { it.startsWith("$brand $prefix", true) }
    fun modelToken(token: String) = token.lowercase() in modelTokens
    fun suggest(prefix: String): List<String> = if (prefix.length < 3) emptyList() else models.filter { it.startsWith(prefix, ignoreCase = true) && !it.equals(prefix, ignoreCase = true) }
    fun emailDomains(prefix: String): List<String> {
        if (!Regex("[A-Za-z0-9][A-Za-z0-9._+%-]{0,62}@[A-Za-z0-9.]{0,40}").matches(prefix)) return emptyList()
        val local = prefix.substringBefore('@')
        if (local.contains("..")) return emptyList()
        val partial = prefix.substringAfter('@')
        return listOf("gmail.com", "outlook.com", "hotmail.com", "yahoo.com", "icloud.com").filter { it.startsWith(partial, true) && !it.equals(partial, true) }.map { "$local@$it" }
    }
}
