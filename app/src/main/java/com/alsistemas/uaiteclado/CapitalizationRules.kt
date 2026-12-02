package com.alsistemas.uaiteclado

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
