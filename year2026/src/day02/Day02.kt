package day02

import check
import readInput

fun main() {
    val testInput = readInput("2026", "Day02_test")
    check(part1(testInput), 16)
    check(part2(testInput), 25)

    val input = readInput("2026", "Day02")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = distanceOfProgram(input.first())

private fun part2(input: List<String>): Int {
    val countByColor = input.first().groupBy { it }.mapValues { it.value.size }.toMutableMap()
    var currentColor = 'r'
    var program = ""
    while (countByColor.any { it.value > 0 }) {
        val nextColor = nextColorsSortedByStepsDes(currentColor).first { countByColor.getOrPut(it) { 0 } > 0 }
        countByColor[nextColor] = countByColor.getValue(nextColor) - 1
        currentColor = nextColor
        program += nextColor
    }
    return distanceOfProgram(program)
}

private fun distanceOfProgram(program: String): Int {
    val colors = listOf('r', 'o', 'y', 'g', 'b', 'v')
    var steps = 0
    for (nextColor in program) {
        do {
            steps++
        } while (colors[steps % colors.size] != nextColor)
    }
    return steps
}

private fun nextColorsSortedByStepsDes(color: Char) = when (color) {
    'r' -> listOf('r', 'v', 'b', 'g', 'y', 'o')
    'o' -> listOf('o', 'r', 'v', 'b', 'g', 'y')
    'y' -> listOf('y', 'o', 'r', 'v', 'b', 'g')
    'g' -> listOf('g', 'y', 'o', 'r', 'v', 'b')
    'b' -> listOf('b', 'g', 'y', 'o', 'r', 'v')
    'v' -> listOf('v', 'b', 'g', 'y', 'o', 'r')
    else -> error("$color not supported")
}
