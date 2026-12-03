package alsistemas.uaiteclado

/** One synchronous editor batch. Exceptions propagate: an uncertain edit must not be retried. */
internal inline fun <T> EditorPort.typingBatch(block: () -> T): T {
    beginBatch()
    try { return block() } finally { endBatch() }
}

/** A rejected deletion is distinct from a rejected commit after deletion. */
internal enum class TypingEditOutcome { DELETE_REFUSED, APPLIED, RECOVERED, UNRECOVERED }

/** Called inside a batch. Recovery is attempted once, only when the caller supplies it. */
internal inline fun EditorPort.replaceTypingText(
    remove: Int, insert: String, recovery: String?, afterDelete: () -> Unit = {}
): TypingEditOutcome {
    if (remove > 0 && !deleteBefore(remove)) return TypingEditOutcome.DELETE_REFUSED
    afterDelete()
    if (commit(insert)) return TypingEditOutcome.APPLIED
    return if (recovery != null && commit(recovery)) TypingEditOutcome.RECOVERED else TypingEditOutcome.UNRECOVERED
}
