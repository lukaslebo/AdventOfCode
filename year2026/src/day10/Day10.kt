package day10

import algorithms.aStar
import check
import readInput
import util.splitByEmptyLines

fun main() {
    val testInput = readInput("2026", "Day10_test")
    check(part1(testInput), 48384)
    check(part2(testInput), 21 * 16 * 34)

    val input = readInput("2026", "Day10")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = input.parseRegions().map { it.minInstructions().sum().toLong() }.reduce(Long::times)
private fun part2(input: List<String>) = input.parseRegions().map { it.minBroadcastInstructions().toLong() }.reduce(Long::times)

private data class Pos(val x: Int, val y: Int) {
    operator fun plus(other: Pos) = Pos(x + other.x, y + other.y)

    fun adjacent() = directions.map { this + it }

    companion object {
        val up = Pos(0, -1)
        val right = Pos(1, 0)
        val down = Pos(0, 1)
        val left = Pos(-1, 0)

        val directions = listOf(up, right, down, left)
    }
}

private data class Region(
    val crystals: Set<Pos>,
    val shelters: Set<Pos>,
    val initialRobots: Set<Pos>,
)

private fun Region.minInstructions(robots: Set<Pos> = initialRobots) = robots.map { minInstructions(it) }

private fun Region.minInstructions(robot: Pos) = aStar(
    from = robot,
    goal = { it in shelters },
    neighboursWithCost = { adjacent().filter { it !in crystals }.map { it to 1 }.toSet() },
)?.cost ?: error("no path found for $robot")

private fun Region.minBroadcastInstructions(): Int {
    val cache = mutableMapOf<Pos, Int>()
    return aStar(
        from = initialRobots,
        goal = { robots -> robots.all { robot -> robot in shelters } },
        neighboursWithCost = {
            Pos.directions.map { dir ->
                map { robot -> (robot + dir).takeIf { next -> next !in crystals } ?: robot }.toSet() to 1
            }
        },
        heuristic = { robots -> robots.maxOf { robot -> cache.getOrPut(robot) { minInstructions(robot) } } },
    )?.cost ?: error("no broadcasting solution found")
}

private fun List<String>.parseRegions() = splitByEmptyLines().map { lines ->
    val crystals = mutableSetOf<Pos>()
    val shelters = mutableSetOf<Pos>()
    val robots = mutableSetOf<Pos>()
    for ((y, line) in lines.withIndex()) {
        for ((x, c) in line.withIndex()) {
            val pos = Pos(x, y)
            when (c) {
                '#' -> crystals += pos
                'S' -> shelters += pos
                '@' -> robots += pos
            }
        }
    }
    Region(
        crystals = crystals,
        shelters = shelters,
        initialRobots = robots,
    )
}
