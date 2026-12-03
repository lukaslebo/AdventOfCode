package day03

import check
import readInput

fun main() {
    val testInput = readInput("2026", "Day03_test")
    check(part1(testInput), 5)
    check(part2(testInput), 6)

    val input = readInput("2026", "Day03")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = input.parseTrees().countSquares()
private fun part2(input: List<String>) = input.parseTrees().countSquares(allowRotation = true)

private data class Pos(val x: Int, val y: Int)

private fun Set<Pos>.countSquares(allowRotation: Boolean = false): Int {
    val squares = mutableSetOf<Set<Pos>>()
    val vertices = createVertices()

    for ((a, b) in vertices) {
        if (a == b) continue

        val dx = b.x - a.x
        val dy = b.y - a.y

        if (dx < 0 || (dx == 0 && dy < 0)) continue

        if (!allowRotation && a.x != b.x && a.y != b.y) continue

        val c = Pos(a.x - dy, a.y + dx)
        val d = Pos(b.x - dy, b.y + dx)

        if (c in this && d in this) {
            squares += setOf(a, b, c, d)
        }
    }
    return squares.size
}

private fun Set<Pos>.createVertices(): Set<Pair<Pos, Pos>> {
    val vertices = mutableSetOf<Pair<Pos, Pos>>()
    for (a in this) {
        for (b in this) {
            vertices += a to b
        }
    }
    return vertices
}

private fun List<String>.parseTrees(): Set<Pos> {
    val trees = mutableSetOf<Pos>()
    for ((y, line) in withIndex()) {
        for ((x, c) in line.withIndex()) {
            if (c == '#') trees += Pos(x, y)
        }
    }
    return trees
}
