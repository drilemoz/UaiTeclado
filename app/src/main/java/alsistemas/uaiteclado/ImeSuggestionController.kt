package alsistemas.uaiteclado

import java.util.concurrent.Executor

/** Main-thread controller. Editor access and View creation remain in the IME. */
internal class ImeSuggestionController(
    executor: Executor,
    post: (() -> Unit) -> Unit,
    private val schedule: (Runnable, Long) -> Unit,
    private val unschedule: (Runnable) -> Unit,
    private val canSchedule: () -> Boolean,
    private val canRead: () -> Boolean,
    private val canSuggest: () -> Boolean,
    private val lexiconReady: () -> Boolean,
    private val readContext: () -> KeyboardLogic.SuggestionContext?,
    private val buildRequest: (KeyboardLogic.SuggestionContext) -> SuggestionRequest,
    private val cacheEpoch: () -> Long,
    private val clearCache: () -> Unit,
    private val onContext: (KeyboardLogic.SuggestionContext?) -> Unit,
    compute: (SuggestionRequest) -> SuggestionResult = SuggestionPipeline::compute
) {
    private val worker = LatestSuggestionWorker(executor, post, compute)
    private var renderer: ((List<String>, String?, List<String>) -> Unit)? = null
    private var context: KeyboardLogic.SuggestionContext? = null
    private var words = emptyList<String>()
    private var evidence = emptyList<String>()
    private var extra = emptyList<String>()
    private var addWord: String? = null
    private var renderedEpoch: Long? = null
    private var pending = false
    private var closed = false
    private val refreshTask = Runnable {
        pending = false
        refreshNow()
    }

    data class Choice(val context: KeyboardLogic.SuggestionContext, val word: String, val addToDictionary: Boolean)

    fun attach(render: (List<String>, String?) -> Unit) = attachExpanded { words, add, _ -> render(words, add) }

    fun attachExpanded(render: (List<String>, String?, List<String>) -> Unit) {
        if (closed) return
        detach()
        renderer = render
    }

    fun detach() {
        cancel()
        renderer = null
        reset()
    }

    private fun reset() {
        context = null; words = emptyList(); evidence = emptyList(); extra = emptyList(); addWord = null; renderedEpoch = null
    }

    fun cancel() {
        unschedule(refreshTask)
        pending = false
        worker.invalidate()
    }

    fun invalidateVisible() {
        cancel()
        clearVisible()
    }

    fun invalidateEditor() {
        invalidateVisible()
        clearCache()
    }

    fun clearVisible() = show(null, emptyList(), emptyList(), null)

    // Fixed window: a burst does not postpone the first refresh indefinitely.
    fun refresh() {
        if (closed || !canSchedule() || renderer == null) return
        worker.invalidate()
        if (pending) return
        pending = true
        schedule(refreshTask, 40L)
    }

    private fun show(nextContext: KeyboardLogic.SuggestionContext?, nextWords: List<String>,
        nextEvidence: List<String>, nextAddWord: String?, nextExtra: List<String> = emptyList(),
        nextEpoch: Long? = null) {
        if (closed) return
        evidence = nextEvidence
        renderedEpoch = nextEpoch
        if (context == nextContext && words == nextWords && addWord == nextAddWord && extra == nextExtra) return
        context = nextContext; words = nextWords; addWord = nextAddWord; extra = nextExtra
        renderer?.invoke(words, addWord, extra)
    }

    private fun refreshNow() {
        if (closed || !canRead() || renderer == null) return
        if (!canSuggest() || !lexiconReady()) { clearVisible(); return }
        val next = readContext()
        onContext(next)
        if (next == null) { clearVisible(); return }
        if (next == context && renderedEpoch == cacheEpoch()) return
        clearVisible()
        val request = buildRequest(next)
        worker.submit(request) { result ->
            if (!closed && canRead() && canSuggest() && renderer != null && request.cacheEpoch == cacheEpoch()) {
                show(next, result.words, result.automatic, result.addWord, result.extra, request.cacheEpoch)
            }
        }
    }

    fun readySuggestions(before: String): List<String> {
        if (closed || !canRead() || !canSuggest() || words.isEmpty() || renderedEpoch != cacheEpoch()) return emptyList()
        val current = KeyboardLogic.suggestionContext(before) ?: return emptyList()
        return if (current == context?.copy(phrase = null, phraseOnly = false)) evidence else emptyList()
    }

    fun choice(index: Int): Choice? {
        if (closed || !canRead() || !canSuggest() || renderer == null || renderedEpoch != cacheEpoch()) return null
        val current = context ?: return null
        val word = (words + extra).getOrNull(index) ?: return null
        return Choice(current, word, word == addWord && word == current.prefix)
    }

    fun close() {
        if (closed) return
        detach()
        closed = true
        worker.close()
    }
}
