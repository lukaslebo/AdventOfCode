package day20

import java.util.ArrayDeque
import check
import readInput

fun main() {
    val testInput = readInput("2018", "Day20_test")
    check(part1(testInput), 31)

    val input = readInput("2018", "Day20")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>): Int {
    val regex = input.single()
    val graph = buildGraph(regex)
    val distances = bfsDistances(graph, Pos(0, 0))
    return distances.values.max()
}

private fun part2(input: List<String>): Int {
    val regex = input.single()
    val graph = buildGraph(regex)
    val distances = bfsDistances(graph, Pos(0, 0))
    return distances.values.count { it >= 1000 }
}

private data class Pos(val x: Int, val y: Int) {
    fun move(dir: Char): Pos = when (dir) {
        'N' -> Pos(x, y - 1)
        'S' -> Pos(x, y + 1)
        'W' -> Pos(x - 1, y)
        'E' -> Pos(x + 1, y)
        else -> error("Invalid direction: $dir")
    }
}

private typealias Graph = MutableMap<Pos, MutableSet<Pos>>

private fun buildGraph(regex: String): Graph {
    val graph: Graph = mutableMapOf()

    var currentPositions: MutableSet<Pos> = mutableSetOf(Pos(0, 0))

    data class Frame(
        val startPositions: Set<Pos>,
        val branchEndPositions: MutableSet<Pos>,
    )

    val stack = ArrayDeque<Frame>()

    for (c in regex) {
        when (c) {
            '^', '$' -> Unit

            'N', 'S', 'E', 'W' -> {
                val newPositions = mutableSetOf<Pos>()
                for (pos in currentPositions) {
                    val next = pos.move(c)
                    graph.getOrPut(pos) { mutableSetOf() }.add(next)
                    graph.getOrPut(next) { mutableSetOf() }.add(pos)
                    newPositions.add(next)
                }
                currentPositions = newPositions
            }

            '(' -> {
                stack.push(
                    Frame(
                        startPositions = currentPositions.toSet(),
                        branchEndPositions = mutableSetOf()
                    )
                )
            }

            '|' -> {
                val frame = stack.peek()
                frame.branchEndPositions.addAll(currentPositions)
                currentPositions = frame.startPositions.toMutableSet()
            }

            ')' -> {
                val frame = stack.pop()
                frame.branchEndPositions.addAll(currentPositions)
                currentPositions = frame.branchEndPositions
            }

            else -> error("Unexpected char in regex: '$c'")
        }
    }

    return graph
}

private fun bfsDistances(graph: Graph, start: Pos): Map<Pos, Int> {
    val dist = mutableMapOf<Pos, Int>()
    val queue: ArrayDeque<Pos> = ArrayDeque()
    dist[start] = 0
    queue.add(start)

    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        val curDist = dist[cur]!!
        for (next in graph[cur].orEmpty()) {
            if (next !in dist) {
                dist[next] = curDist + 1
                queue.add(next)
            }
        }
    }

    return dist
}
