package day11

import check
import readInput
import util.ascending
import util.greaterThan
import util.lessThan
import util.mergeOverlappingRanges
import util.size

fun main() {
    val testInput = readInput("2026", "Day11_test")
    check(part1(testInput), 3545)
    check(part2(testInput), 40)

    val input = readInput("2026", "Day11")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>): Long = input.map { it.parseInstruction() }
    .fold(2026L) { acc, instruction ->
        if (instruction.condition.evaluate(acc)) instruction.execute(acc) else acc
    }

private fun part2(input: List<String>): Long = input.map { it.parseInstruction() }
    .reversed()
    .fold(listOf(2026L..2026L)) { accumulatorRanges, instruction ->
        accumulatorRanges.flatMap { range ->
            val prevRange = (instruction.undo(range.first)..instruction.undo(range.last)).ascending()
            when (val cond = instruction.condition) {
                is GreaterThan -> listOfNotNull(range.lessThan(cond.y + 1), prevRange.greaterThan(cond.y))
                is LessThan -> listOfNotNull(range.greaterThan(cond.y - 1), prevRange.lessThan(cond.y))
                True -> listOf(prevRange)
            }
        }.mergeOverlappingRanges()
    }.sumOf { it.size() }

private data class Instruction(
    val operation: Operation,
    val condition: Condition,
) : Operation by operation

private interface Operation {
    fun execute(acc: Long): Long
    fun undo(acc: Long): Long
}

private sealed interface Condition {
    fun evaluate(acc: Long): Boolean
}

private data class Add(val x: Long) : Operation {
    override fun execute(acc: Long) = acc + x
    override fun undo(acc: Long) = acc - x
}

private data class Sub(val x: Long) : Operation {
    override fun execute(acc: Long) = x - acc
    override fun undo(acc: Long) = x - acc
}

private data class GreaterThan(val y: Long) : Condition {
    override fun evaluate(acc: Long) = acc > y
}

private data class LessThan(val y: Long) : Condition {
    override fun evaluate(acc: Long) = acc < y
}

private object True : Condition {
    override fun evaluate(acc: Long) = true
}

private fun String.parseInstruction(): Instruction {
    val (a, sign, b, _, comparison, y) = "acc = (acc|-?\\d+) ([+-]) (acc|-?\\d+)( if acc ([<>]) (-?\\d+))?".toRegex().matchEntire(this)?.destructured
        ?: error("could not parse instruction")
    val operation = when (sign) {
        "+" -> Add(b.toLong())
        "-" -> Sub(a.toLong())
        else -> error("sign $sign not supported")
    }
    val condition = when (comparison) {
        ">" -> GreaterThan(y.toLong())
        "<" -> LessThan(y.toLong())
        else -> True
    }
    return Instruction(operation, condition)
}
