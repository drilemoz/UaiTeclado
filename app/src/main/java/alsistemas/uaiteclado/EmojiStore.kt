package alsistemas.uaiteclado

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Only explicitly inserted glyphs, counts and favorites; never editor text or searches. */
internal class EmojiStore(context: Context) {
    private val prefs = context.getSharedPreferences("emoji_usage", Context.MODE_PRIVATE)
    private fun read(key: String): List<String> = runCatching {
        val array = JSONArray(prefs.getString(key, "[]") ?: "[]")
        (0 until array.length().coerceAtMost(48)).map { array.getString(it) }.filter(EmojiCatalog::valid).distinct()
    }.getOrDefault(emptyList())
    fun recent() = read("recent")
    fun favorites() = read("favorites")
    private fun counts() = runCatching { JSONObject(prefs.getString("counts", "{}") ?: "{}") }.getOrDefault(JSONObject())
    fun frequent(): List<String> {
        val data = counts()
        return data.keys().asSequence().filter(EmojiCatalog::valid).sortedWith(compareByDescending<String> { data.optInt(it) }.thenBy { it }).take(48).toList()
    }
    fun usage(): Map<String, Int> {
        val data = counts()
        return data.keys().asSequence().filter(EmojiCatalog::valid).associateWith { data.optInt(it) }
    }
    fun record(glyph: String) {
        if (!EmojiCatalog.valid(glyph)) return
        val data = counts(); data.put(glyph, (data.optInt(glyph).coerceIn(0, 999_999) + 1))
        prefs.edit().putString("recent", JSONArray(EmojiCatalog.record(recent(), glyph)).toString()).putString("counts", data.toString()).apply()
    }
    fun toggle(glyph: String) {
        if (!EmojiCatalog.valid(glyph)) return
        val current = favorites()
        val next = if (glyph in current) current - glyph else EmojiCatalog.record(current, glyph)
        prefs.edit().putString("favorites", JSONArray(next).toString()).apply()
    }
    fun clear() { prefs.edit().clear().apply() }
    fun quick() = (favorites() + frequent() + EmojiCatalog.defaults).distinct().take(8)
}
