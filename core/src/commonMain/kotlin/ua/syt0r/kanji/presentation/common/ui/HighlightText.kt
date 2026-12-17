package ua.syt0r.kanji.presentation.common.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

fun findHighlightRanges(
    text: String,
    terms: List<String>
): List<IntRange> {
    if (text.isEmpty() || terms.isEmpty()) return emptyList()
    val validTerms = terms.filter { it.isNotEmpty() }.distinct()
    if (validTerms.isEmpty()) return emptyList()

    val lowerText = text.lowercase()
    val rawRanges = mutableListOf<IntRange>()
    for (term in validTerms) {
        val lowerTerm = term.lowercase()
        var startIndex = 0
        while (startIndex <= lowerText.length - lowerTerm.length) {
            val found = lowerText.indexOf(lowerTerm, startIndex)
            if (found < 0) break
            rawRanges.add(found until (found + lowerTerm.length))
            startIndex = found + lowerTerm.length
        }
    }
    if (rawRanges.isEmpty()) return emptyList()

    rawRanges.sortWith(compareBy<IntRange> { it.first }.thenBy { it.last })
    val merged = mutableListOf<IntRange>()
    var current = rawRanges.first()
    for (i in 1 until rawRanges.size) {
        val next = rawRanges[i]
        if (next.first <= current.last + 1) {
            current = current.first..maxOf(current.last, next.last)
        } else {
            merged.add(current)
            current = next
        }
    }
    merged.add(current)
    return merged
}

fun buildHighlightedAnnotatedString(
    text: String,
    terms: List<String>,
    highlightStyle: SpanStyle
): AnnotatedString {
    val ranges = findHighlightRanges(text, terms)
    if (ranges.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        for (range in ranges) {
            addStyle(highlightStyle, range.first, range.last + 1)
        }
    }
}

fun AnnotatedString.Builder.appendHighlighted(
    text: String,
    ranges: List<IntRange>,
    highlightStyle: SpanStyle?
) {
    val baseOffset = length
    append(text)
    if (highlightStyle != null) {
        for (range in ranges) {
            addStyle(highlightStyle, baseOffset + range.first, baseOffset + range.last + 1)
        }
    }
}

fun sliceRangesForSegment(
    globalRanges: List<IntRange>,
    segmentStart: Int,
    segmentLength: Int
): List<IntRange> {
    if (globalRanges.isEmpty() || segmentLength <= 0) return emptyList()
    val segmentEnd = segmentStart + segmentLength - 1
    return globalRanges.mapNotNull { r ->
        val overlapStart = maxOf(r.first, segmentStart)
        val overlapEnd = minOf(r.last, segmentEnd)
        if (overlapStart <= overlapEnd) {
            (overlapStart - segmentStart)..(overlapEnd - segmentStart)
        } else {
            null
        }
    }
}
