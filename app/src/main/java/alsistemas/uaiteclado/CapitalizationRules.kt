package alsistemas.uaiteclado

/** Only infer lower case after a successful, ordinary letter insertion in a known cursor. */
internal object CapitalizationRules {
    const val RECONCILE_MS = 120L

    fun canInferLowercase(text: String, previousStart: Int, previousEnd: Int,
                         currentStart: Int, currentEnd: Int,
                         sentenceOrWordMode: Boolean, characterMode: Boolean): Boolean =
        sentenceOrWordMode && !characterMode && text.length == 1 && text[0].isLetter() &&
            previousStart >= 0 && previousStart == previousEnd &&
            currentStart > previousStart && currentStart - previousStart == 1 && currentStart == currentEnd

    fun selectionChanged(previousStart: Int, previousEnd: Int, newStart: Int, newEnd: Int): Boolean =
        previousStart != newStart || previousEnd != newEnd
}

/** Main-thread trailing deadline with at most one queued callback. */
internal class CapitalizationReconcile(
    private val now: () -> Long,
    private val schedule: (Runnable, Long) -> Unit,
    private val unschedule: (Runnable) -> Unit,
    private val reconcile: () -> Unit
) {
    private var deadline: Long? = null
    private val task = Runnable { runDue() }

    fun defer() {
        val alreadyPending = deadline != null
        deadline = now() + CapitalizationRules.RECONCILE_MS
        if (!alreadyPending) schedule(task, CapitalizationRules.RECONCILE_MS)
    }

    fun cancel() {
        if (deadline == null) return
        deadline = null
        unschedule(task)
    }

    private fun runDue() {
        val remaining = (deadline ?: return) - now()
        if (remaining > 0) schedule(task, remaining)
        else {
            deadline = null
            reconcile()
        }
    }
}
