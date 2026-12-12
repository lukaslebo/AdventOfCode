package day12

import check
import readInput
import util.splitByEmptyLines

fun main() {
    val testInput = readInput("2026", "Day12_test")
    check(part1(testInput), 19472200)
    //check(part2(testInput), 0)

    val input = readInput("2026", "Day12")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>): Int {
    val roomById = input.parseRooms().associateBy { it.id }
    val workshopWalls = roomById.expand()
    return 0
}

private fun part2(input: List<String>): Int {
    return input.size
}

private data class Pos(val x: Int, val y: Int) {
    operator fun plus(other: Pos) = Pos(x + other.x, y + other.y)
    operator fun times(factor: Int) = Pos(x * factor, y * factor)
}

private data class Room(
    val id: Char,
    val size: Int,
    val recursiveMap: Map<Pos, Char>,
    val mundaneWalls: Set<Pos>,
)

private fun List<String>.parseRooms() =
    splitByEmptyLines().windowed(size = 3, step = 3).map { (name, recursive, mundane) ->
        val id = name.last().removePrefix("Room \"").removeSuffix("\":").single()
        val recursiveMap = mutableMapOf<Pos, Char>()
        for ((y, line) in recursive.withIndex()) {
            for ((x, c) in line.withIndex()) {
                recursiveMap += Pos(x, y) to c
            }
        }
        val mundaneWalls = mutableSetOf<Pos>()
        for ((y, line) in mundane.withIndex()) {
            for ((x, c) in line.withIndex()) {
                if (c == '#') {
                    mundaneWalls += Pos(x, y)
                }
            }
        }
        Room(
            id = id,
            size = mundane.first().length,
            recursiveMap = recursiveMap,
            mundaneWalls = mundaneWalls,
        )
    }

private fun Map<Char, Room>.expand(times: Int = 8, initial: Char = 'T'): Set<Pos> {
    val size = getValue(initial).size
    var room = getValue(initial).recursiveMap
    repeat(times) {
        room = room.flatMap { (pos, id) ->
            val refPos = pos * size
            getValue(id).recursiveMap.map { (childPos, childId) ->
                childPos + refPos to childId
            }
        }.toMap()
    }
    return room.flatMap { (pos, id) ->
        val refPos = pos * size
        getValue(id).mundaneWalls.map { wall -> wall + refPos }
    }.toSet()
}
