package day08

import check
import readInput

fun main() {
    val testInput = readInput("2026", "Day08_test")
    check(part1(testInput), "dceacbed")
    check(part2(testInput), "edebcaac")

    val input = readInput("2026", "Day08")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = input.parsePasswordSpec().generatePassword()
private fun part2(input: List<String>) = input.parsePasswordSpec(offset = 100_000_000_000_000L).generatePassword()

private data class PasswordSpec(
    val seed: String,
    val start: Long,
    val length: Int,
)

private fun List<String>.parsePasswordSpec(offset: Long = 0) = PasswordSpec(
    seed = first().removePrefix("Seed: "),
    start = get(1).removePrefix("Password start: ").toLong() + offset,
    length = last().removePrefix("Password length: ").toInt(),
)

private fun PasswordSpec.generatePassword(): String {
    val lengths = mutableListOf(seed.length.toLong())

    var n = 1L
    while (lengths.last() <= start + length) {
        lengths += lengths.last() + n++
    }

    fun charAt(index: Long): Char {
        if (index in seed.indices) {
            return seed[index.toInt()]
        }
        val step = lengths.indexOfFirst { it > index }
        val lastIndex = lengths[step] - 1
        val distanceFromEnd = lastIndex - index
        val originalIndex = step + distanceFromEnd - 1
        return charAt(originalIndex)
    }

    val zeroBasedStart = start - 1
    return (0 until length).map { charAt(zeroBasedStart + it) }.joinToString("")
}
