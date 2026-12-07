package alsistemas.uaiteclado

/** Local layout preference. Narrow windows keep the full keyboard usable. */
internal enum class OneHandMode(val label: String) {
    FULL("Completo"), LEFT("Esquerda"), RIGHT("Direita");

    fun opposite() = when (this) { LEFT -> RIGHT; RIGHT -> LEFT; FULL -> FULL }
    fun compact(availableDp: Int) = this != FULL && availableDp >= 350

    companion object {
        const val PREF = "one_hand_mode"
        const val KEYBOARD_WEIGHT = 0.80f
        const val CONTROL_WEIGHT = 0.20f
        fun parse(value: String?) = values().firstOrNull { it.name == value } ?: FULL
    }
}
