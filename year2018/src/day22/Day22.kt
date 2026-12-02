package day22

import kotlin.math.abs
import algorithms.aStar
import check
import readInput

fun main() {
    val testInput = readInput("2018", "Day22_test")
    check(part1(testInput), 114)
    check(part2(testInput), 45)

    val input = readInput("2018", "Day22")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = input.parseCave().createMap().map { it.value.riskLevel }.sum()
private fun part2(input: List<String>) = input.parseCave().timeToRescue()

private enum class Region(val riskLevel: Int, val symbol: Char) {
    Rocky(0, '.'),
    Wet(1, '='),
    Narrow(2, '|'),
}

private enum class Tool(val unsupportedRegion: Region) {
    Torch(Region.Wet),
    ClimbingGear(Region.Narrow),
    Neither(Region.Rocky);

    fun supports(region: Region) = unsupportedRegion != region
    fun switch(region: Region) = Tool.entries.single { it != this && it.unsupportedRegion != region }
}

private data class Pos(val x: Int, val y: Int) {
    fun left() = Pos(x - 1, y)
    fun right() = Pos(x + 1, y)
    fun up() = Pos(x, y - 1)
    fun down() = Pos(x, y + 1)

    fun adjacent() = listOf(left(), right(), up(), down())

    fun manhattanDistanceTo(other: Pos) = abs(x - other.x) + abs(y - other.y)
}

private class Cave(val depth: Int, val target: Pos) {
    private val caveMap = mutableMapOf<Pos, Region>()
    private val erosionLevelCache = mutableMapOf<Pos, Int>()
    private val gcm = 48271 * 16807

    fun Pos.region(): Region = caveMap.getOrPut(this) { Region.entries[erosionLevel() % 3] }

    private fun Pos.erosionLevel(): Int = erosionLevelCache.getOrPut(this) {
        val geologicIndex = if (this == target) 0
        else if (y == 0) (x * 16807) % gcm
        else if (x == 0) (y * 48271) % gcm
        else (left().erosionLevel() * up().erosionLevel()) % gcm

        ((geologicIndex + depth) % 20183)
    }
}

private fun Cave.createMap(): Map<Pos, Region> {
    val map = mutableMapOf<Pos, Region>()
    for (y in 0..target.y) {
        for (x in 0..target.x) {
            val pos = Pos(x, y)
            map[pos] = pos.region()
        }
    }
    return map
}

private fun Cave.timeToRescue(): Int {
    data class State(val pos: Pos, val tool: Tool)

    val node = aStar(
        from = State(Pos(0, 0), Tool.Torch),
        goal = { it.pos == target && it.tool == Tool.Torch },
        neighboursWithCost = {
            pos.adjacent().filter { it.x >= 0 && it.y >= 0 && tool.supports(it.region()) }.map { State(it, tool) to 1 }.toSet() +
                (State(pos, tool.switch(pos.region())) to 7)
        },
        heuristic = { it.pos.manhattanDistanceTo(target) },
    ) ?: error("no path found")
    return node.cost
}

private fun List<String>.parseCave(): Cave {
    val depth = first().removePrefix("depth: ").toInt()
    val target = get(1).removePrefix("target: ").split(",").map { it.toInt() }.let { (x, y) -> Pos(x, y) }
    return Cave(depth, target)
}
