package day23

import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.min
import check
import readInput

fun main() {
    val testInput1 = readInput("2018", "Day23_test_part1")
    val testInput2 = readInput("2018", "Day23_test_part2")
    check(part1(testInput1), 7)
    check(part2(testInput2), 36)

    val input = readInput("2018", "Day23")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>): Int {
    val nanobots = input.parseNanobots()
    val nanobot = nanobots.maxBy { it.signalRange }
    return nanobots.count { it.pos.manhattanDistanceTo(nanobot.pos) <= nanobot.signalRange }
}

private fun part2(input: List<String>): Int {
    val nanobots = input.parseNanobots()

    val minX = nanobots.minOf { it.pos.x }
    val maxX = nanobots.maxOf { it.pos.x }
    val minY = nanobots.minOf { it.pos.y }
    val maxY = nanobots.maxOf { it.pos.y }
    val minZ = nanobots.minOf { it.pos.z }
    val maxZ = nanobots.maxOf { it.pos.z }

    var size = 1
    val maxRange = listOf(
        abs(minX), abs(maxX),
        abs(minY), abs(maxY),
        abs(minZ), abs(maxZ)
    ).max()
    while (size < maxRange) size *= 2

    data class Cube(
        val pos: Pos,
        val size: Int,
        val botsInRange: Int,
        val minDistToOrigin: Int,
    )

    fun cubeMinDistToOrigin(pos: Pos, size: Int): Int {
        val dx = min(abs(pos.x), abs(pos.x + size - 1))
        val dy = min(abs(pos.y), abs(pos.y + size - 1))
        val dz = min(abs(pos.z), abs(pos.z + size - 1))
        return dx + dy + dz
    }

    fun botIntersectsCube(bot: Nanobot, pos: Pos, size: Int): Boolean {
        val clampedPos = Pos(
            bot.pos.x.coerceIn(pos.x, pos.x + size - 1),
            bot.pos.y.coerceIn(pos.y, pos.y + size - 1),
            bot.pos.z.coerceIn(pos.z, pos.z + size - 1),
        )
        return bot.pos.manhattanDistanceTo(clampedPos) <= bot.signalRange
    }

    fun countBotsInRangeOfCube(pos: Pos, size: Int): Int = nanobots.count { botIntersectsCube(it, pos, size) }

    val queue = PriorityQueue<Cube>(compareByDescending<Cube> { it.botsInRange }.thenBy { it.minDistToOrigin }.thenBy { it.size })
    val initialX = -size
    val initialY = -size
    val initialZ = -size
    val initialPos = Pos(initialX, initialY, initialZ)
    val initialBots = countBotsInRangeOfCube(initialPos, 2 * size)
    val initialDist = cubeMinDistToOrigin(initialPos, 2 * size)

    queue += Cube(
        pos = initialPos,
        size = 2 * size,
        botsInRange = initialBots,
        minDistToOrigin = initialDist
    )

    while (queue.isNotEmpty()) {
        val cube = queue.poll()
        if (cube.size == 1) {
            return cube.minDistToOrigin
        }
        val half = cube.size / 2
        for (dx in listOf(0, half)) {
            for (dy in listOf(0, half)) {
                for (dz in listOf(0, half)) {
                    val next = Pos(cube.pos.x + dx, cube.pos.y + dy, cube.pos.z + dz)
                    val bots = countBotsInRangeOfCube(next, half)
                    val dist = cubeMinDistToOrigin(next, half)
                    queue.add(
                        Cube(
                            pos = next,
                            size = half,
                            botsInRange = bots,
                            minDistToOrigin = dist
                        )
                    )
                }
            }
        }
    }

    error("No solution found")
}

private data class Nanobot(
    val pos: Pos,
    val signalRange: Int,
)

private data class Pos(val x: Int, val y: Int, val z: Int) {
    fun manhattanDistanceTo(other: Pos) = abs(x - other.x) + abs(y - other.y) + abs(z - other.z)
}

private fun List<String>.parseNanobots() = map { line ->
    val pattern = "pos=<(-?\\d+),(-?\\d+),(-?\\d+)>, r=(\\d+)".toRegex()
    val (x, y, z, r) = pattern.matchEntire(line)!!.groupValues.drop(1).map { it.toInt() }
    Nanobot(Pos(x, y, z), r)
}
