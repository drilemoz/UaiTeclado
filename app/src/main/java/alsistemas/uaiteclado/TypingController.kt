package alsistemas.uaiteclado

/** Minimal editor contract; no Android types or editor reference retained between events. */
internal interface EditorPort {
    fun selectedText(): String?
    fun before(limit: Int): String?
    fun after(limit: Int): String?
    fun beginBatch()
    fun endBatch()
    fun deleteBefore(units: Int): Boolean
    fun deleteCodePoint(): Boolean
    fun commit(text: String): Boolean
    fun sendDelete()
}

/** Main-thread state machine for text edits, cursor tracking and reversible corrections. */
internal class TypingController(private val nowMs: () -> Long = { System.nanoTime() / 1_000_000L }) {
    var cursorStart = -1; private set
    var cursorEnd = -1; private set
    private val learning = PersonalLearningSession()
    private var lastCompleted: String? = null
    private val phraseLearning = PhraseLearningSession()
    fun resetWordLearning() { learning.reset(); lastCompleted = null }
    private data class PunctuationInput(val text: String, val cursor: Int, val time: Long)
    private var lastPunctuationInput: PunctuationInput? = null
    private var contextualUndo: Pair<Int, AutoCorrection.Undo>? = null
    fun resetLearning() { resetWordLearning(); phraseLearning.reset(); lastPunctuationInput = null; contextualUndo = null }
    private var correctionUndo: AutoCorrection.Undo? = null
    private var undoSelection = -1
    private var restoredWord: AutoCorrection.Undo? = null
    private var restoredSelection = -1
    fun clearCorrectionUndo() { correctionUndo = null; undoSelection = -1 }
    private fun clearRestoredWord() { restoredWord = null; restoredSelection = -1 }
    fun clearCorrectionState() { clearCorrectionUndo(); clearRestoredWord(); lastPunctuationInput = null; contextualUndo = null }
    fun reset(start: Int = -1, end: Int = -1) {
        clearCorrectionState(); resetLearning(); cursorStart = start; cursorEnd = end
    }
    fun ensureSelection(start: Int, end: Int) {
        if (cursorStart < 0 || cursorEnd < 0) reset(start, end)
    }
    fun updateSelection(start: Int, end: Int) {
        if (correctionUndo != null && (start != undoSelection || end != undoSelection)) clearCorrectionUndo()
        if (restoredWord != null && (start != restoredSelection || end != restoredSelection)) clearRestoredWord()
        if (start != cursorStart || end != cursorEnd) resetLearning()
        cursorStart = start; cursorEnd = end
    }
    private fun trackCommit(removed: Int, inserted: Int) {
        if (cursorStart >= 0 && cursorEnd >= 0) {
            val end = (minOf(cursorStart, cursorEnd) - removed + inserted).coerceAtLeast(0)
            cursorStart = end; cursorEnd = end
        }
    }
    private inline fun <T> editorOperation(fallback: T, block: () -> T): T = try {
        block()
    } catch (_: RuntimeException) {
        reset()
        fallback
    }
    fun commit(editor: EditorPort?, text: String, options: AutoCorrection.Options?, ready: (String) -> List<String>,
        learnContext: ((String, String) -> Unit)? = null, learnPhrase: ((List<String>) -> Unit)? = null, smartPunctuation: Boolean = false, doubleSpace: Boolean = true, prosePeriodSpacing: Boolean = false, learn: ((String) -> Unit)? = null) {
        editorOperation(Unit) {
            val previous = lastPunctuationInput?.takeIf { it.cursor == cursorStart && cursorStart == cursorEnd }
            lastPunctuationInput = null; contextualUndo = null
            val inspect = smartPunctuation && (SmartPunctuation.tracksMark(text) ||
                (doubleSpace && text == " " && previous?.text == " ") ||
                (SmartPunctuation.tracksMark(previous?.text) && text.length == 1 && text[0].isLetter()))
            val scoped = if (inspect || (AutoCorrection.isBoundary(text) && (learn != null || learnPhrase != null))) EditorReadCache.scoped(editor) else editor
            val oldCursor = cursorStart.takeIf { it == cursorEnd } ?: -1
            if (inspect && scoped != null && smartEdit(scoped, text, previous, doubleSpace, learn != null, learnPhrase != null, prosePeriodSpacing)) return@editorOperation
            commitInternal(scoped, text, options, ready, learn, learnContext, learnPhrase)
            if (smartPunctuation && cursorStart >= 0 && oldCursor >= 0 && cursorStart == cursorEnd && (text == " " || SmartPunctuation.tracksMark(text)))
                lastPunctuationInput = PunctuationInput(text, cursorStart, nowMs())
        }
    }
    /** Consume only a manual space at an intact shortcut boundary. */
    fun expandShortcut(editor: EditorPort?, entries: Map<String, String>): Boolean {
        if (editor == null || entries.isEmpty() || cursorStart < 0 || cursorStart != cursorEnd) return false
        return editorOperation(true) {
            if (!editor.selectedText().isNullOrEmpty()) return@editorOperation false
            val before = editor.before(22) ?: return@editorOperation false
            val after = editor.after(1) ?: return@editorOperation false
            val (original, expansion) = TextShortcuts.match(before, after, entries) ?: return@editorOperation false
            if (before.length == original.length && cursorStart != original.length) return@editorOperation false
            editor.typingBatch {
                val insert = expansion + " "
                val outcome = editor.replaceTypingText(original.length, insert, original + " ") {
                    clearCorrectionState(); resetLearning()
                }
                when (outcome) {
                    TypingEditOutcome.DELETE_REFUSED -> false
                    TypingEditOutcome.APPLIED -> { trackCommit(original.length, insert.length); true }
                    TypingEditOutcome.RECOVERED -> { trackCommit(original.length, original.length + 1); true }
                    TypingEditOutcome.UNRECOVERED -> { reset(); true }
                }
            }
        }
    }
    private fun smartEdit(editor: EditorPort, input: String, previous: PunctuationInput?, doubleSpace: Boolean,
                          learnWord: Boolean, learnPhrase: Boolean, prosePeriodSpacing: Boolean): Boolean {
        if (cursorStart < 0 || cursorStart != cursorEnd || !editor.selectedText().isNullOrEmpty()) return false
        val before = editor.before(SmartPunctuation.READ_LIMIT) ?: return false
        val after = editor.after(24) ?: return false
        val edit = SmartPunctuation.decide(before, after, input, previous?.text,
            previous?.let { nowMs() - it.time } ?: Long.MAX_VALUE, doubleSpace, prosePeriodSpacing) ?: return false
        editor.typingBatch {
            val outcome = editor.replaceTypingText(edit.remove, edit.insert,
                before.takeLast(edit.remove).takeIf { edit.remove > 0 }) {
                clearCorrectionState(); resetLearning()
            }
            if (outcome == TypingEditOutcome.DELETE_REFUSED) return false
            if (outcome != TypingEditOutcome.APPLIED) { reset(); return true }
            trackCommit(edit.remove, edit.insert.length)
            if (edit.undo && cursorStart >= 0) {
                contextualUndo = cursorStart to AutoCorrection.Undo(before.takeLast(edit.remove),
                    before.dropLast(edit.remove).takeLast(24) + edit.insert, after, edit.insert.length)
            }
            if (SmartPunctuation.tracksMark(input) && cursorStart >= 0) lastPunctuationInput = PunctuationInput(input, cursorStart, nowMs())
            if (edit.remove == 0 && input.length == 1 && input[0].isLetter()) {
                if (learnWord) learning.append(input)
                if (learnPhrase) phraseLearning.append(input)
            }
            return true
        }
    }
    private fun commitInternal(editor: EditorPort?, text: String, options: AutoCorrection.Options?, ready: (String) -> List<String>,
        learn: ((String) -> Unit)?, learnContext: ((String, String) -> Unit)?, learnPhrase: ((List<String>) -> Unit)?) {
        clearCorrectionUndo()
        if (editor == null) { reset(); return }
        if (learn == null) resetWordLearning()
        if (learnPhrase == null) phraseLearning.reset()
        val phraseBoundary = learnPhrase != null && text.length == 1 && text[0] in " \n\t!?"
        val phraseCandidate = if (learnPhrase != null && phraseBoundary) phraseCandidate(editor) else null
        var replacement: String? = null
        val boundary = text.length == 1 && text[0].isWhitespace()
        val candidate = if (learn != null && boundary) learningCandidate(editor) else null
        val previous = lastCompleted?.takeIf {
            learnContext != null && text == " " && candidate != null &&
                editor.before(96)?.let { before ->
                    KeyboardLogic.suggestionContext(before)?.previous?.lastOrNull() == it &&
                        before.endsWith("$it $candidate")
                } == true
        }
        if (learnContext == null || (!boundary && (text.length != 1 || !text[0].isLetter()))) lastCompleted = null
        if (!correctBoundary(editor, text, options, ready) { change ->
            if (change.original == phraseCandidate?.lastOrNull()) replacement = change.replacement
        }) {
            clearRestoredWord()
            if (editor.commit(text)) {
                trackCommit(0, text.length)
                if (learnPhrase != null) {
                    if (phraseBoundary) phraseLearning.complete(phraseCandidate, phraseCandidate?.lastOrNull(), text, if (phraseCandidate != null) editor.before(PhraseMemory.READ_LIMIT) else null)?.let(learnPhrase)
                    else phraseLearning.append(text)
                }
                if (boundary) {
                    resetWordLearning()
                    if (candidate != null) {
                        learn?.invoke(candidate)
                        if (text == " " && learnContext != null && candidate.all(Char::isLetter)) {
                            if (previous != null) learnContext(previous, candidate)
                            lastCompleted = candidate
                        }
                    }
                }
                else if (learn != null) learning.append(text)
            } else reset()
        } else {
            resetWordLearning()
            if (learnPhrase != null) phraseLearning.complete(phraseCandidate, replacement, text, if (phraseCandidate != null && replacement != null) editor.before(PhraseMemory.READ_LIMIT) else null)?.let(learnPhrase)
            else phraseLearning.reset()
        }
    }
    /** Context feedback only for a locally completed word still intact at the cursor. */
    fun learningPrevious(editor: EditorPort?, context: KeyboardLogic.SuggestionContext): String? = editorOperation(null) {
        val previous = lastCompleted ?: return@editorOperation null
        if (editor == null || cursorStart < 0 || cursorStart != cursorEnd ||
            context.previous.lastOrNull() != WordForms.canonical(previous.lowercase(WordForms.locale))) return@editorOperation null
        val reads = EditorReadCache.scoped(editor) ?: return@editorOperation null
        if (!reads.selectedText().isNullOrEmpty() || reads.after(24) != "" ||
            (context.prefix.isNotEmpty() && learningCandidate(reads) != context.prefix)) return@editorOperation null
        previous.takeIf { reads.before(96)?.endsWith("$it ${context.prefix}") == true }
    }
    fun rememberLearningChoice(editor: EditorPort?, word: String) = editorOperation(Unit) {
        if (word.isNotEmpty() && word.all(Char::isLetter) && cursorStart >= 0 && cursorStart == cursorEnd &&
            editor?.after(24) == "" && editor.before(96)?.endsWith("$word ") == true) lastCompleted = word
    }
    fun phraseCandidate(editor: EditorPort?): List<String>? {
        if (!phraseLearning.hasCandidate() || editor == null || cursorStart < 0 || cursorStart != cursorEnd || !editor.selectedText().isNullOrEmpty()) return null
        return phraseLearning.candidate(editor.before(PhraseMemory.READ_LIMIT), editor.after(24))
    }
    fun finishPhraseForAction(editor: EditorPort?, candidate: List<String>?, replacement: String?): List<String>? =
        phraseLearning.complete(candidate, replacement, "", if (candidate != null && replacement != null) editor?.before(PhraseMemory.READ_LIMIT) else null)
    fun learningCandidate(editor: EditorPort?): String? {
        if (!learning.hasCandidate() || editor == null || cursorStart < 0 || cursorStart != cursorEnd || !editor.selectedText().isNullOrEmpty()) return null
        return learning.candidate(editor.before(96), editor.after(24))
    }
    /** True means the delimiter was consumed; do not issue a second edit on failure. */
    fun correctBoundary(editor: EditorPort?, separator: String, options: AutoCorrection.Options?, ready: (String) -> List<String>, onCorrected: ((AutoCorrection.Change) -> Unit)? = null): Boolean {
        if (editor == null || options?.enabled != true || (separator.isNotEmpty() && !AutoCorrection.isBoundary(separator))) return false
        if (cursorStart < 0 || cursorStart != cursorEnd || !editor.selectedText().isNullOrEmpty()) return false
        val before = editor.before(96) ?: return false
        // No editable token can end here. Do not query the right side just to reject it.
        val last = before.lastOrNull()
        if (last == null || (!last.isLetter() && Character.getType(last) != Character.NON_SPACING_MARK.toInt())) {
            clearRestoredWord()
            return false
        }
        val after = editor.after(24) ?: return false
        val restored = restoredWord
        if (restored != null && cursorStart == restoredSelection && cursorEnd == restoredSelection && restored.matches(before, after, false)) {
            clearRestoredWord(); return false
        }
        clearRestoredWord()
        val change = AutoCorrection.decide(before, after, options, ready(before), separator = separator) ?: return false
        editor.typingBatch {
            val outcome = editor.replaceTypingText(change.original.length, change.replacement + separator, change.original + separator)
            if (outcome == TypingEditOutcome.DELETE_REFUSED) return false
            if (outcome == TypingEditOutcome.APPLIED) {
                trackCommit(change.original.length, change.replacement.length + separator.length)
                onCorrected?.invoke(change)
                if (separator.isNotEmpty() && cursorStart >= 0) {
                    correctionUndo = change.undo(separator); undoSelection = cursorStart
                }
            } else {
                if (outcome == TypingEditOutcome.RECOVERED) trackCommit(change.original.length, change.original.length + separator.length)
                else reset()
            }
            return true
        }
    }
    private fun undoCorrection(editor: EditorPort, allowed: Boolean, rejected: ((String) -> Unit)?): Boolean {
        val undo = correctionUndo ?: return false
        val expected = undoSelection
        clearCorrectionUndo()
        if (!allowed || expected < 0 || cursorStart != expected || cursorEnd != expected) return false
        if (!undo.matches(editor.before(96), editor.after(24), !editor.selectedText().isNullOrEmpty())) return false
        editor.typingBatch {
            val outcome = editor.replaceTypingText(undo.deleteLength, undo.original, undo.expectedBefore.takeLast(undo.deleteLength))
            if (outcome == TypingEditOutcome.DELETE_REFUSED) return false
            if (outcome == TypingEditOutcome.APPLIED) {
                trackCommit(undo.deleteLength, undo.original.length)
                restoredWord = AutoCorrection.Undo(undo.original, undo.expectedBefore.dropLast(undo.deleteLength) + undo.original, undo.expectedAfter, undo.original.length)
                restoredSelection = cursorStart
                if (!undo.contextual) rejected?.invoke(undo.original)
            } else reset()
            return true
        }
    }
    fun erase(editor: EditorPort?, privateField: Boolean, correctionAllowed: Boolean, rejected: ((String) -> Unit)? = null) {
        editorOperation(Unit) { eraseInternal(if (privateField) editor else EditorReadCache.scoped(editor), privateField, correctionAllowed, rejected) }
    }
    private fun eraseInternal(editor: EditorPort?, privateField: Boolean, correctionAllowed: Boolean, rejected: ((String) -> Unit)?) {
        val contextual = contextualUndo
        resetLearning()
        if (editor == null) { reset(); return }
        if (!privateField && contextual != null && cursorStart == contextual.first && cursorEnd == contextual.first &&
            contextual.second.matches(editor.before(96), editor.after(24), !editor.selectedText().isNullOrEmpty())) {
            val undo = contextual.second
            editor.typingBatch {
                val outcome = editor.replaceTypingText(undo.deleteLength, undo.original, undo.expectedBefore.takeLast(undo.deleteLength))
                if (outcome != TypingEditOutcome.DELETE_REFUSED) {
                    if (outcome == TypingEditOutcome.APPLIED) trackCommit(undo.deleteLength, undo.original.length)
                    else reset()
                    return
                }
            }
        }
        if (undoCorrection(editor, correctionAllowed && !privateField, rejected)) return
        clearRestoredWord()
        if (!privateField && !editor.selectedText().isNullOrEmpty()) {
            if (editor.commit("")) trackCommit(0, 0) else reset()
        } else if (privateField) {
            editor.sendDelete(); reset()
        } else {
            if (!editor.deleteCodePoint()) {
                val before = editor.before(2)
                if (before == null || (before.length == 1 && Character.isLowSurrogate(before[0]))) editor.sendDelete()
                else if (before.isNotEmpty()) {
                    val units = Character.charCount(before.codePointBefore(before.length))
                    if (!editor.deleteBefore(units)) editor.sendDelete()
                }
            }
            // UTF-16 selection may change by two units. Wait for editor acknowledgement.
            reset()
        }
    }
    data class EditorSnapshot(val context: KeyboardLogic.SuggestionContext, val after: String)
    fun snapshot(editor: EditorPort?, personal: Boolean = false, addressField: Boolean = false, search: Boolean = false, phrases: Boolean = false, contextualPunctuation: Boolean = false, phoneOnly: Boolean = false): EditorSnapshot? =
        editorOperation(null) { snapshotInternal(editor, personal, addressField, search, phrases, contextualPunctuation, phoneOnly) }
    private fun snapshotInternal(editor: EditorPort?, personal: Boolean, addressField: Boolean, search: Boolean, phrases: Boolean, contextualPunctuation: Boolean, phoneOnly: Boolean): EditorSnapshot? {
        if (editor == null || (cursorStart >= 0 && cursorEnd >= 0 && cursorStart != cursorEnd) ||
            !editor.selectedText().isNullOrEmpty()) return null
        val after = editor.after(24) ?: return null
        // The phrase window contains the shorter spelling window. Reuse it when
        // available; a host that rejects the larger read still gets normal suggestions.
        val phraseBefore = if (phrases && !addressField && EditorTextRules.safeSuggestionRight(after))
            editor.before(PhraseMemory.READ_LIMIT) else null
        val before = phraseBefore?.takeLast(96) ?: editor.before(96) ?: return null
        if (phoneOnly) {
            if (!personal || after.isNotEmpty() || before.length !in 5..11 || !before.all(Char::isDigit)) return null
            return EditorSnapshot(KeyboardLogic.SuggestionContext(before, emptyList(), personalOnly = true, phoneOnly = true), after)
        }
        val phrase = phraseBefore?.let(PhraseMemory::query)
        // Numeric and model prefixes in ordinary prose are eligible only for the phrase memory.
        if (phrase != null && phrase.prefix.isNotEmpty() && phrase.prefix.any(Char::isDigit))
            return EditorSnapshot(KeyboardLogic.SuggestionContext(phrase.prefix, emptyList(), phrase = phrase, phraseOnly = true), after)
        // The browser omnibox is both an address and a search field: prefer saved
        // structured addresses, otherwise offer local word suggestions for search.
        if (personal && (!search || addressField)) PersonalDictionaryLogic.context(before, after, addressField && !search)?.let { return EditorSnapshot(it, after) }
        if ((addressField && !search) || !EditorTextRules.safeSuggestionRight(after)) return null
        val context = KeyboardLogic.suggestionContext(before)?.copy(phrase = phrase,
            punctuation = if (contextualPunctuation && !addressField && !search && after.isEmpty() && cursorStart >= 0 && cursorStart == cursorEnd) (ContextualGrammar.span(before) ?: ContextualPunctuation.span(before)) else null) ?: return null
        return EditorSnapshot(if (search) EditorLanguagePolicy.searchContext(context) ?: return null else context, after)
    }
    fun acceptSuggestion(editor: EditorPort?, context: KeyboardLogic.SuggestionContext, word: String, personal: Boolean = false, addressField: Boolean = false, search: Boolean = false, phrases: Boolean = false, spacing: Boolean = false, punctuation: Boolean = false, contextualPunctuation: Boolean = false, phoneOnly: Boolean = false, learnPhrase: ((List<String>) -> Unit)? = null): Boolean =
        editorOperation(false) {
            // acceptSuggestionInternal resets learning, so keep the phrase session across a successful tap.
            val saved = if (learnPhrase != null && !spacing && !punctuation && !addressField) phraseLearning.copy() else null
            val done = acceptSuggestionInternal(editor, context, word, personal, addressField, search, phrases, spacing, punctuation, contextualPunctuation, phoneOnly)
            if (done && saved != null) {
                phraseLearning.restore(saved)
                phraseLearning.accept(context.prefix, word, editor?.before(PhraseMemory.READ_LIMIT))?.let { learnPhrase?.invoke(it) }
            }
            done
        }
    private fun acceptSuggestionInternal(editor: EditorPort?, context: KeyboardLogic.SuggestionContext, word: String, personal: Boolean, addressField: Boolean, search: Boolean, phrases: Boolean, spacing: Boolean, punctuation: Boolean, contextualPunctuation: Boolean, phoneOnly: Boolean): Boolean {
        if (editor == null) return false
        val snapshot = snapshot(editor, personal, addressField, search, phrases, contextualPunctuation, phoneOnly) ?: return false
        if (snapshot.context != context) return false
        clearCorrectionState()
        if (spacing && punctuation) return false
        val prefix = if (punctuation) {
            val span = context.punctuation ?: return false
            if (!contextualPunctuation || addressField || search || snapshot.after.isNotEmpty() || word != span.replacement || context.personalOnly || context.phraseOnly || cursorStart < 0 || cursorStart != cursorEnd) return false
            if (editor.before(span.original.length) != span.original) return false
            span.original
        } else if (spacing) {
            val span = context.spacing ?: return false
            if (addressField || search || word != span.replacement || context.personalOnly || context.phraseOnly) return false
            if (editor.before(span.original.length) != span.original) return false
            span.original
        } else context.prefix
        val contextualEdit = punctuation || spacing
        val contextualGuard = if (contextualEdit) {
            val before = editor.before(96) ?: return false
            if (!before.endsWith(prefix)) return false
            before.dropLast(prefix.length).takeLast(24)
        } else ""
        resetLearning()
        val text = if (addressField) word else EditorTextRules.suggestionText(word, snapshot.after)
        editor.typingBatch {
            val outcome = editor.replaceTypingText(prefix.length, text, prefix.takeIf { it.isNotEmpty() })
            if (outcome == TypingEditOutcome.APPLIED) {
                trackCommit(prefix.length, text.length)
                if (contextualEdit && cursorStart >= 0 && cursorStart == cursorEnd) {
                    contextualUndo = cursorStart to AutoCorrection.Undo(prefix, contextualGuard + text, snapshot.after, text.length)
                }
                return true
            }
            // A rejected insertion without deletion needs no recovery.
            if (prefix.isNotEmpty() && outcome == TypingEditOutcome.UNRECOVERED) reset()
            return false
        }
    }
    /** A native paste is a single opaque request; acceptance is not proof of an edit. */
    fun pasteCurrent(action: () -> Boolean): Boolean {
        reset()
        return try { action() } catch (_: RuntimeException) { false } finally { reset() }
    }
    /** Explicit paste never runs autocorrection or reads the editor. */
    fun paste(editor: EditorPort?, text: String): Boolean {
        clearCorrectionState()
        resetLearning()
        // A single commit avoids partial pastes or duplicate retries.
        val accepted = try { editor?.commit(text) == true } catch (_: RuntimeException) { false }
        if (accepted) trackCommit(0, text.length) else reset()
        return accepted
    }
}
