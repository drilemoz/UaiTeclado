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
    compute: (SuggestionRequest) -> SuggestionResult = SuggestionPipeline::compute,
    private val touchRevision: () -> Long = { 0L },
    diagnostics: KeyboardDiagnosticCounters? = null
) {
    private val worker = LatestSuggestionWorker(executor, post, compute, diagnostics)
    private var renderer: ((List<String>, String?, List<String>) -> Unit)? = null
    private var context: KeyboardLogic.SuggestionContext? = null
    private var words = emptyList<String>()
    private var evidence = emptyList<String>()
    private var extra = emptyList<String>()
    private var addWord: String? = null
    private var spacingChoice: String? = null
    private var punctuationChoice: String? = null
    private var renderedEpoch: Long? = null
    private var renderedTouchRevision: Long? = null
    private var pending = false
    private var holding = false
    private var holdEpoch: Long? = null
    private val expireHold = Runnable {
        if (holding) clearVisible()
    }
    private var closed = false
    private val refreshTask = Runnable {
        pending = false
        refreshNow()
    }

    data class Choice(val context: KeyboardLogic.SuggestionContext, val word: String, val addToDictionary: Boolean, val spacing: Boolean = false, val punctuation: Boolean = false, val offered: List<String> = emptyList())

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
        context = null; words = emptyList(); evidence = emptyList(); extra = emptyList(); addWord = null; spacingChoice = null; punctuationChoice = null; renderedEpoch = null; renderedTouchRevision = null
    }

    fun cancel() {
        unschedule(refreshTask)
        stopHold()
        pending = false
        // Cancellation also revokes previously rendered choices and automatic evidence.
        renderedEpoch = null; renderedTouchRevision = null; evidence = emptyList()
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

    private fun stopHold() {
        if (holding) unschedule(expireHold)
        holding = false
        holdEpoch = null
    }

    fun clearVisible() {
        stopHold()
        show(null, emptyList(), emptyList(), null)
    }

    // Fixed window: a burst does not postpone the first refresh indefinitely.
    fun refresh(typing: Boolean = false) {
        if (closed || !canSchedule() || renderer == null) return
        // The first refresh already invalidated the worker. No new job can be
        // submitted while this fixed-window task is pending.
        if (pending) return
        worker.invalidate()
        pending = true
        schedule(refreshTask, if (typing) 65L else 40L)
    }

    private fun show(nextContext: KeyboardLogic.SuggestionContext?, nextWords: List<String>,
        nextEvidence: List<String>, nextAddWord: String?, nextExtra: List<String> = emptyList(),
        nextEpoch: Long? = null, nextSpacing: String? = null, nextPunctuation: String? = null, nextTouchRevision: Long? = null) {
        if (closed) return
        spacingChoice = nextSpacing
        punctuationChoice = nextPunctuation
        evidence = nextEvidence
        renderedEpoch = nextEpoch
        renderedTouchRevision = nextTouchRevision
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
        val revision = touchRevision()
        if (next == context && renderedEpoch == cacheEpoch() && renderedTouchRevision == revision) return
        val old = context
        val epoch = cacheEpoch()
        val retain = old != null && words.isNotEmpty() && !old.personalOnly && !next.personalOnly &&
            !old.phraseOnly && !next.phraseOnly && old.previous == next.previous && old.clause == next.clause &&
            old.phrase == null && next.phrase == null && old.spacing == null && next.spacing == null &&
            old.punctuation == null && next.punctuation == null && old.prefix.isNotEmpty() &&
            next.prefix.length > old.prefix.length && next.prefix.startsWith(old.prefix) &&
            (if (holding) holdEpoch == epoch else renderedEpoch == epoch) &&
            spacingChoice == null && punctuationChoice == null && addWord == null
        if (retain) {
            // Keep pixels briefly, never the authority to apply or autocorrect old text.
            renderedEpoch = null; renderedTouchRevision = null; evidence = emptyList()
            if (!holding) { holding = true; holdEpoch = epoch; schedule(expireHold, 90L) }
        } else clearVisible()
        val request = buildRequest(next)
        worker.submit(request) { result ->
            if (!closed && canRead() && canSuggest() && renderer != null && request.cacheEpoch == cacheEpoch() && revision == touchRevision()) {
                stopHold()
                show(next, result.words, result.automatic, result.addWord, result.extra, request.cacheEpoch, result.spacingChoice, result.punctuationChoice, revision)
            }
        }
    }

    fun readySuggestions(before: String): List<String> {
        if (closed || !canRead() || !canSuggest() || words.isEmpty() || renderedEpoch != cacheEpoch()) return emptyList()
        val current = KeyboardLogic.suggestionContext(before) ?: return emptyList()
        return if (current == context?.copy(phrase = null, phraseOnly = false, punctuation = null)) evidence else emptyList()
    }

    fun choice(index: Int): Choice? {
        if (closed || pending || holding || !canRead() || !canSuggest() || renderer == null || renderedEpoch != cacheEpoch() || renderedTouchRevision != touchRevision()) return null
        val current = context ?: return null
        val word = (if (index < words.size) words.getOrNull(index) else extra.getOrNull(index - words.size)) ?: return null
        return Choice(current, word, word == addWord && word == current.prefix, word == spacingChoice, word == punctuationChoice, words)
    }

    fun close() {
        if (closed) return
        detach()
        closed = true
        worker.close()
    }
}
