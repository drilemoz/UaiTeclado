package alsistemas.uaiteclado

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Shared by settings and IME in the same process; mutations occur on the main thread. */
internal class PersonalDictionaryStore private constructor(context: Context) {
    private val prefs = Prefs(context.applicationContext)
    private val persistence = LearningPersistence.get(context)
    private val logic = PersonalDictionaryLogic()
    init {
        val saved = runCatching { JSONArray(prefs.store.getString(KEY, "[]") ?: "[]") }.getOrNull()
        if (saved != null) logic.restore((0 until minOf(saved.length(), PersonalDictionaryLogic.MAX_ENTRIES)).mapNotNull { i ->
            saved.optJSONObject(i)?.let { PersonalDictionaryLogic.Entry(it.optString("text"), it.optBoolean("manual"),
                it.optInt("uses", 1).coerceIn(1, PersonalDictionaryLogic.MAX_USES), it.optBoolean("intentional", false)) }
        })
        // Bundled list: merged once, so terms the user later removes do not come back.
        if (!prefs.bool(SEED_PREF, false)) runCatching {
            context.applicationContext.assets.open(SEED_ASSET).bufferedReader().use { it.readText() }
        }.onSuccess {
            if (logic.importList(it).added > 0) save()
            prefs.put(SEED_PREF, true)
        }
    }
    fun entries() = logic.entries()
    fun suggestionIndex() = logic.suggestionIndex()
    fun add(text: String) = logic.add(text).also { if (it) save() }
    fun importList(text: String) = logic.importList(text).also { if (it.added > 0) save() }
    fun importVocabulary(values: List<VocabularyTextImport.Candidate>): Int = logic.importVocabulary(values).also { if (it > 0) save() }
    fun observeContactChoice(text: String) {
        if (prefs.bool("personal_dictionary") && prefs.bool(PersonalDictionaryLogic.CONTACT_RANK_PREF, false) && logic.reinforceContact(text))
            persistence.mark(KEY, ::encode)
    }
    fun remove(text: String) = logic.remove(text).also { if (it) save() }
    fun clear() { logic.clear(); save() }
    fun clearPending() = logic.clearPending()
    fun clearAutomatic() { if (logic.removeAutomatic()) save() }
    fun removeAutomaticErrors() {
        if (BundledLexicons.ready && logic.removeAutomaticErrors()) save()
    }
    fun observe(text: String) {
        if (!prefs.bool("personal_dictionary") || !prefs.bool("personal_learning")) return
        if (logic.observe(text, prefs.bool("personal_addresses", false), KeyboardLogic.isKnownWord(text) || VocabularyLexicon.recognizes(text) || CityLexicon.contains(text),
                prefs.store.getInt(PersonalDictionaryLogic.THRESHOLD_PREF, PersonalDictionaryLogic.WORD_OBSERVATIONS),
                prefs.bool(PersonalDictionaryLogic.RENEW_PREF, true), prefs.bool(PersonalDictionaryLogic.ABBREVIATIONS_PREF, true))) persistence.mark(KEY, ::encode)
    }
    fun observeChoice(text: String, keptOriginal: Boolean) {
        if (!prefs.bool("personal_dictionary") || !prefs.bool("personal_learning")) return
        val changed = if (keptOriginal && prefs.bool(PersonalDictionaryLogic.ABBREVIATIONS_PREF, true))
            logic.observeKeptAbbreviation(text) || logic.reinforce(text) else logic.reinforce(text)
        if (changed) persistence.mark(KEY, ::encode)
    }
    fun protects(token: String) = prefs.bool("personal_dictionary") && logic.protects(token)
    private fun save() { persistence.discard(KEY); prefs.put(KEY, encode()) }
    private fun encode(): String {
        val json = JSONArray()
        logic.entries().forEach { json.put(JSONObject().put("text", it.text).put("manual", it.manual).put("uses", it.uses).put("intentional", it.intentional)) }
        return json.toString()
    }
    companion object {
        const val KEY = ImePreferencePolicy.DICTIONARY_KEY
        private const val SEED_PREF = "personal_dictionary_seed_v1"
        private const val SEED_ASSET = "alsistemas/dicionario-inicial.txt"
        private var instance: PersonalDictionaryStore? = null
        @Synchronized fun get(context: Context): PersonalDictionaryStore = instance ?: PersonalDictionaryStore(context).also { instance = it }
    }
}
