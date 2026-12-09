package day09

import check
import readInput

fun main() {
    val testInput1 = readInput("2026", "Day09_test_1")
    val testInput2 = readInput("2026", "Day09_test_2")
    check(part1(testInput1), 290521)
    check(part1(testInput2), 1853455)
    check(part2(testInput1), 662985)
    check(part2(testInput2), 2663193)

    val input = readInput("2026", "Day09")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = input.parseDamagedMainboard()
    .partiallyRepairMainboard()
    .printingCost()

private fun part2(input: List<String>) = (input.parseDamagedMainboard()
    .fullyRepairMainboard() ?: error("could not repair mainboard"))
    .printingCost()

private enum class Shape(
    val code: Char,
    val cost: Int,
    val obstructedDirections: Set<Direction>,
    val connectingDirections: Set<Direction>
) {
    Obstruction('#', 0, Direction.entries.toSet(), setOf()),
    DamagedTrace('.', 0, setOf(), setOf()),
    Vertical('|', 2, setOf(Direction.Left, Direction.Right), setOf(Direction.Up, Direction.Down)),
    Horizontal('-', 3, setOf(Direction.Up, Direction.Down), setOf(Direction.Left, Direction.Right)),
    CornerDownRight('F', 5, setOf(Direction.Left, Direction.Up), setOf(Direction.Right, Direction.Down)),
    CornerDownLeft('7', 7, setOf(Direction.Right, Direction.Up), setOf(Direction.Left, Direction.Down)),
    CornerTopRight('L', 11, setOf(Direction.Left, Direction.Down), setOf(Direction.Right, Direction.Up)),
    CornerTopLeft('J', 13, setOf(Direction.Right, Direction.Down), setOf(Direction.Left, Direction.Up));

    companion object {
        val connectingShapes = setOf(
            Vertical,
            Horizontal,
            CornerDownRight,
            CornerDownLeft,
            CornerTopRight,
            CornerTopLeft,
        )
    }
}

private enum class Direction {
    Up, Right, Down, Left;

    fun opposite(): Direction = when (this) {
        Up -> Down
        Right -> Left
        Down -> Up
        Left -> Right
    }
}

private data class Pos(val x: Int, val y: Int) {
    operator fun plus(other: Pos) = Pos(x + other.x, y + other.y)

    fun move(direction: Direction) = when (direction) {
        Direction.Up -> Pos(x, y - 1)
        Direction.Right -> Pos(x + 1, y)
        Direction.Down -> Pos(x, y + 1)
        Direction.Left -> Pos(x - 1, y)
    }
}

private fun List<String>.parseDamagedMainboard(): Map<Pos, Shape> {
    val damagedMainboard = mutableMapOf<Pos, Shape>()
    for ((y, line) in withIndex()) {
        for ((x, c) in line.withIndex()) {
            damagedMainboard += Pos(x, y) to Shape.entries.single { it.code == c }
        }
    }
    return damagedMainboard
}

private fun Map<Pos, Shape>.partiallyRepairMainboard(): Map<Pos, Shape> {
    val partiallyRepairedMainboard = toMutableMap()
    do {
        val repairs = partiallyRepairedMainboard.repair()
    } while (repairs > 0)
    return partiallyRepairedMainboard
}

private fun Map<Pos, Shape>.fullyRepairMainboard(): Map<Pos, Shape>? {
    val partiallyRepairedMainboard = partiallyRepairMainboard()
    if (partiallyRepairedMainboard.isFullyRepaired() && partiallyRepairedMainboard.isOneClosedLoop()) {
        return partiallyRepairedMainboard
    }
    if (hasClosedLoops()) {
        return null
    }

    val (pos, candidates) = partiallyRepairedMainboard.filter { it.value == Shape.DamagedTrace }
        .keys.associateWith { deducePossibleShapes(it) }
        .minByOrNull { it.value.size }
        ?: return null
    for (candidate in candidates) {
        val repairedMainboard = buildMap {
            putAll(partiallyRepairedMainboard)
            put(pos, candidate)
        }.fullyRepairMainboard() ?: continue
        if (repairedMainboard.isFullyRepaired()) {
            return repairedMainboard
        }
    }
    return null
}

private fun MutableMap<Pos, Shape>.repair(): Int {
    var repairs = 0
    for ((pos, shape) in this) {
        if (shape != Shape.DamagedTrace) continue
        val deducedShape = deducePossibleShapes(pos).singleOrNull() ?: continue
        this[pos] = deducedShape
        repairs++
    }
    return repairs
}

private fun Map<Pos, Shape>.deducePossibleShapes(pos: Pos): Set<Shape> {
    val shape = getValue(pos)
    if (shape != Shape.DamagedTrace) return setOf(shape)
    val obstructedDirections = mutableSetOf<Direction>()
    val connectingDirections = mutableSetOf<Direction>()
    for (dir in Direction.entries) {
        val opposite = dir.opposite()
        val shapeInDirection = getOrDefault(pos.move(dir), Shape.Obstruction)
        if (opposite in shapeInDirection.connectingDirections) connectingDirections += dir
        else if (opposite in shapeInDirection.obstructedDirections) obstructedDirections += dir
    }
    return Shape.connectingShapes.filter {
        it.obstructedDirections.intersect(connectingDirections).isEmpty() &&
                it.connectingDirections.intersect(obstructedDirections).isEmpty()
    }.toSet()
}

private fun Map<Pos, Shape>.printingCost() = entries.sumOf { (pos, shape) ->
    val positionFactor = 1 + pos.y + (pos.x * 1000L)
    shape.cost * positionFactor
}

private fun Map<Pos, Shape>.isFullyRepaired() = values.none { it == Shape.DamagedTrace }

private fun Map<Pos, Shape>.isOneClosedLoop(): Boolean {
    val start = Pos(0, 0)
    var current = start
    var dir = getValue(start).connectingDirections.first()
    val seen = mutableSetOf<Pos>()
    do {
        seen += current
        current = current.move(dir)
        dir = getValue(current).connectingDirections.first { it.opposite() != dir }
    } while (current !in seen)
    return seen == filter { it.value in Shape.connectingShapes }.keys
}

private fun Map<Pos, Shape>.hasClosedLoops(): Boolean {
    val seen = mutableSetOf<Pos>()
    val connectingShapePositions = entries.filter { it.value in Shape.connectingShapes }.map { it.key }.toMutableSet()
    while (connectingShapePositions.isNotEmpty()) {
        val start = connectingShapePositions.first()
        var current = start
        var dir: Direction? = getValue(start).connectingDirections.first()
        while (current !in seen && dir != null) {
            seen += current
            connectingShapePositions -= current

            current = current.move(dir)
            dir = getValue(current).connectingDirections.find { it.opposite() != dir }
            if (current == start) return true
        }
    }
    return false
}

private fun Map<Pos, Shape>.prettyPrint() {
    val yRange = 0..keys.maxOf { it.y }
    val xRange = 0..keys.maxOf { it.x }
    for (y in yRange) {
        for (x in xRange) {
            print(getValue(Pos(x, y)).code)
        }
        println()
    }
    println()
}
