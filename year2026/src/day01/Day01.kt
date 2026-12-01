package day01

import check
import readInput

fun main() {
    val testInput = readInput("2026", "Day01_test")
    check(part1(testInput), 186276)
    check(part2(testInput), 193050)

    val input = readInput("2026", "Day01")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = input.parseIds()
    .groupBy { it }.entries
    .sortedByDescending { it.value.size }
    .take(3)
    .map { it.key }
    .reduce(Int::times)

private fun part2(input: List<String>) = input.parseIds()
    .groupBy { it }.entries
    .sortedBy { it.value.size }
    .take(3)
    .map { it.key }
    .reduce(Int::times)

private fun List<String>.parseIds() = map { it.toInt() }
