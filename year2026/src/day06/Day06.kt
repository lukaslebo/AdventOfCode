package day06

import kotlin.math.sqrt
import check
import readInput

fun main() {
    val testInput = readInput("2026", "Day06_test")
    check(part1(testInput), 6)
    check(part2(testInput), "12,22")

    val input = readInput("2026", "Day06")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>): Int {
    val graph = input.parseGraph()
    val corners = graph.filter { it.value.size == 2 }.map { it.key }
    val distanceByNodes = corners.map { graph.distanceByNode(it) }
    val nodesWithEqualDistances = distanceByNodes.reduce { distanceByNode1, distanceByNode2 ->
        distanceByNode1.filter { (key, value) -> distanceByNode2[key] == value }
    }
    return nodesWithEqualDistances.entries.single().key
}

private fun part2(input: List<String>): String {
    val graph = input.parseGraph()

    val pos1 = if (input.size < 10) Pos(11, 20) else Pos(47, 30)
    val pos2 = if (input.size < 10) Pos(10, 22) else Pos(29, 59)
    val pos3 = if (input.size < 10) Pos(12, 20) else Pos(56, 35)
    val targetLight = if (input.size < 10) 7 else 2026

    val sideLength = sqrt(graph.size.toDouble()).toInt() - 1
    val corners = graph.filterValues { it.size == 2 }.keys
    val cornerA = corners.first()
    val distancesA = graph.distanceByNode(cornerA)
    val adjacentCorners = corners
        .filter { it != cornerA }
        .filter { distancesA.getValue(it) == sideLength }
    val cornerB = adjacentCorners[0]
    val cornerC = adjacentCorners[1]
    val distancesB = graph.distanceByNode(cornerB)
    val distancesC = graph.distanceByNode(cornerC)

    val gridPositionByLight = graph.keys.associateWith { light ->
        val a = distancesA.getValue(light)
        val b = distancesB.getValue(light)
        val c = distancesC.getValue(light)
        val x = (a - b + sideLength) / 2
        val y = (a - c + sideLength) / 2
        Pos(x, y)
    }

    val directions = listOf(
        Pos(1, 0),
        Pos(-1, 0),
        Pos(0, 1),
        Pos(0, -1)
    )
    val gridPos1 = gridPositionByLight.getValue(1)
    val gridPos2 = gridPositionByLight.getValue(2)
    val gridPos3 = gridPositionByLight.getValue(3)

    val originAndDirections = directions.flatMap { dx ->
        directions
            .filter { dy -> dx.x * dy.x + dx.y * dy.y == 0 }
            .mapNotNull { dy ->
                val origin = Pos(
                    pos1.x - gridPos1.x * dx.x - gridPos1.y * dy.x,
                    pos1.y - gridPos1.x * dx.y - gridPos1.y * dy.y,
                )

                fun transform(pos: Pos) = Pos(
                    origin.x + pos.x * dx.x + pos.y * dy.x,
                    origin.y + pos.x * dx.y + pos.y * dy.y,
                )
                if (transform(gridPos2) == pos2 && transform(gridPos3) == pos3) Triple(origin, dx, dy)
                else null
            }
    }.single()

    val (origin, dx, dy) = originAndDirections
    val targetGridPos = gridPositionByLight.getValue(targetLight)
    val targetPos = Pos(
        origin.x + targetGridPos.x * dx.x + targetGridPos.y * dy.x,
        origin.y + targetGridPos.x * dx.y + targetGridPos.y * dy.y
    )
    return "${targetPos.x},${targetPos.y}"
}

private fun List<String>.parseGraph(): Map<Int, Set<Int>> {
    val map = associate { line ->
        val (left, right) = line.split("-")
        left.toInt() to right.split(",").map { it.toInt() }.toMutableSet()
    }.toMutableMap()
    for ((from, tos) in map.entries.toList()) {
        for (to in tos) {
            map.getOrPut(to) { mutableSetOf() } += from
        }
    }
    return map
}

private fun Map<Int, Set<Int>>.distanceByNode(start: Int): Map<Int, Int> {
    val queue = ArrayDeque<Pair<Int, Int>>()
    queue += start to 0
    val distanceByNode = mutableMapOf<Int, Int>()
    while (queue.isNotEmpty()) {
        val (current, distance) = queue.removeFirst()
        if (current in distanceByNode) continue
        distanceByNode[current] = distance
        for (next in get(current) ?: continue) {
            queue += next to (distance + 1)
        }
    }
    return distanceByNode
}

private data class Pos(val x: Int, val y: Int)
