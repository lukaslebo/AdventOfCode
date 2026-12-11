package util

fun List<LongRange>.mergeOverlappingRanges(): List<LongRange> {
    if (isEmpty()) return emptyList()

    val sorted = sortedBy { it.first }

    val merged = mutableListOf<LongRange>()
    var current = sorted.first()

    for (next in sorted.drop(1)) {
        if (next.first <= current.last + 1) {
            current = current.first..maxOf(current.last, next.last)
        } else {
            merged += current
            current = next
        }
    }
    merged += current
    return merged
}

fun LongRange.size(): Long = last - first + 1

fun LongRange.ascending(): LongRange =
    if (first <= last) this else last..first

fun LongRange.lessThan(limit: Long) =
    if (last < limit) this
    else if (first >= limit) null
    else first until limit

fun LongRange.greaterThan(limit: Long) =
    if (first > limit) this
    else if (last <= limit) null
    else (limit + 1)..last
