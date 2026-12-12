package day12

import java.util.PriorityQueue
import check
import readInput
import util.splitByEmptyLines

fun main() {
    val testInput = readInput("2026", "Day12_test")
    check(part1(testInput), 19472200)

    val input = readInput("2026", "Day12")
    println(part1(input))
}

private fun part1(input: List<String>): Long {
    val roomById = input.parseRooms().associateBy { it.id }
    val workshop = roomById.getValue('T')
    val maxX = workshop.sizeByRecursionLevel(8) - 1
    return workshop.pathsForRecursionLevel(8)
        .filter { it.from.x == 0L && it.to.x == maxX }
        .minOf { it.distance }
}

private data class Pos(val x: Long, val y: Long) {
    operator fun plus(other: Pos) = Pos(x + other.x, y + other.y)
    operator fun times(factor: Long) = Pos(x * factor, y * factor)

    fun neighbours() = listOf(
        Pos(x, y - 1),
        Pos(x + 1, y),
        Pos(x, y + 1),
        Pos(x - 1, y),
    )
}

private data class Room(
    val id: Char,
    val baseSize: Int,
    val recursiveMap: Map<Pos, Char>,
    val mundaneTiles: Set<Pos>,
) {
    val pathsByRecursionLevel = mutableMapOf<Int, List<Path>>()
    val sizeByRecursionLevel = mutableMapOf<Int, Long>()

    init {
        roomById[id] = this
    }

    companion object {
        val roomById = mutableMapOf<Char, Room>()
    }
}

private data class Path(val from: Pos, val to: Pos, val distance: Long)

private fun Room.pathsForRecursionLevel(level: Int): List<Path> {
    return pathsByRecursionLevel.getOrPut(level) {
        if (level < 0) mundanePaths()
        else {
            val prevSize = sizeByRecursionLevel(level - 1)
            val pathsByFrom = recursiveMap.flatMap { (pos, id) ->
                Room.roomById.getValue(id)
                    .pathsForRecursionLevel(level - 1)
                    .map { it.copy(from = (pos * prevSize) + it.from, to = (pos * prevSize) + it.to) }
            }.groupBy { it.from }
            val size = sizeByRecursionLevel(level)
            val boundaries = pathsByFrom.keys.filter { it.x == 0L || it.x == size - 1L || it.y == 0L || it.y == size - 1L }
            val queue = PriorityQueue<Path>(compareBy { it.distance })
            val visited = mutableSetOf<Pair<Pos, Pos>>()
            queue += boundaries.flatMap { pathsByFrom.getValue(it) }
            val pathsAndDistance = mutableListOf<Path>()
            while (queue.isNotEmpty()) {
                val path = queue.poll()
                if (path.from to path.to in visited) continue
                visited += path.from to path.to
                if (path.to in boundaries) {
                    pathsAndDistance += path
                    continue
                }
                val connectingPaths = path.to.neighbours().flatMap { pathsByFrom[it] ?: emptyList() }
                for ((_, to, distance) in connectingPaths) {
                    if (path.from to to in visited || to == path.from) continue
                    queue += path.copy(to = to, distance = path.distance + distance + 1)
                }
            }
            pathsAndDistance
        }
    }
}

private fun Room.mundanePaths(): List<Path> {
    val boundaries = mundaneTiles.filter { it.x == 0L || it.x == baseSize - 1L || it.y == 0L || it.y == baseSize - 1L }.toSet()
    val pathsAndDistance = mutableListOf<Path>()
    val visited = mutableSetOf<Pair<Pos, Pos>>()
    val queue = PriorityQueue<Path>(compareBy { it.distance })
    queue += boundaries.map { Path(from = it, to = it, distance = 0) }
    while (queue.isNotEmpty()) {
        val path = queue.poll()
        visited += path.from to path.to
        if (path.to in boundaries && path.to != path.from) {
            pathsAndDistance += path
            continue
        }
        queue += path.to.neighbours()
            .filter { path.from to it !in visited && it in mundaneTiles }
            .map { path.copy(to = it, distance = path.distance + 1) }
    }
    return pathsAndDistance
}

private fun Room.sizeByRecursionLevel(level: Int): Long = sizeByRecursionLevel.getOrPut(level) {
    if (level < 0) baseSize.toLong() else sizeByRecursionLevel(level - 1) * baseSize
}

private fun List<String>.parseRooms() =
    splitByEmptyLines().windowed(size = 3, step = 3).map { (name, recursive, mundane) ->
        val id = name.last().removePrefix("Room \"").removeSuffix("\":").single()
        val recursiveMap = recursive.transpose { pos, c -> pos to c }.toMap()
        val mundaneTiles = mundane.transpose { pos, c -> pos.takeIf { c == '.' } }.toSet()
        Room(
            id = id,
            baseSize = mundane.first().length,
            recursiveMap = recursiveMap,
            mundaneTiles = mundaneTiles,
        )
    }

private fun <T> List<String>.transpose(transform: (pos: Pos, c: Char) -> T?) = flatMapIndexed { y, line -> line.mapIndexed { x, c -> Pos(x.toLong(), y.toLong()) to c } }
    .mapNotNull { transform(it.first, it.second) }
