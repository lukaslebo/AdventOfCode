package day07

import check
import com.microsoft.z3.Context
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import readInput

fun main() {
    val testInput = readInput("2026", "Day07_test")
    check(part1(testInput), "10185,13797")

    val input = readInput("2026", "Day07")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = input.solveLocation("SHOVEL")
private fun part2(input: List<String>) = input.solveLocation("X")

data class Pos(val x: Int, val y: Int)
private sealed interface Instruction
private data class At(val name: String, val pos: Pos) : Instruction
private data class From(val name: String, val delta: Pos, val reference: String) : Instruction
private data class Between(val name: String, val first: String, val second: String) : Instruction

private data class PositionVars(
    val x: RealExpr,
    val y: RealExpr,
)

private fun List<String>.solveLocation(target: String): String = with(Context()) {
    val instructions = map(String::parseInstruction)

    val locations = instructions.flatMap {
        when (it) {
            is At -> listOf(it.name)
            is From -> listOf(it.name, it.reference)
            is Between -> listOf(it.name, it.first, it.second)
        }
    }

    val positions = locations.associateWith { name ->
        PositionVars(
            x = mkRealConst("${name}_x"),
            y = mkRealConst("${name}_y"),
        )
    }

    val solver = mkSolver()

    fun position(name: String) = positions.getValue(name)

    for (instruction in instructions) {
        when (instruction) {
            is At -> {
                val p = position(instruction.name)

                solver.add(
                    mkEq(p.x, mkReal(instruction.pos.x)),
                    mkEq(p.y, mkReal(instruction.pos.y)),
                )
            }

            is From -> {
                val p = position(instruction.name)
                val reference = position(instruction.reference)

                solver.add(
                    mkEq(p.x, mkAdd(reference.x, mkReal(instruction.delta.x))),
                    mkEq(p.y, mkAdd(reference.y, mkReal(instruction.delta.y))),
                )
            }

            is Between -> {
                val p = position(instruction.name)
                val first = position(instruction.first)
                val second = position(instruction.second)

                solver.add(
                    mkEq(
                        mkMul(mkReal(2), p.x),
                        mkAdd(first.x, second.x),
                    ),
                    mkEq(
                        mkMul(mkReal(2), p.y),
                        mkAdd(first.y, second.y),
                    ),
                )
            }
        }
    }

    require(solver.check() == Status.SATISFIABLE)

    val result = position(target)
    val x = solver.model.evaluate(result.x, true) as RatNum
    val y = solver.model.evaluate(result.y, true) as RatNum

    fun RatNum.toInt() = numerator.int / denominator.int
    "${x.toInt()},${y.toInt()}"
}

private fun String.parseInstruction(): Instruction {
    return """([A-Z]+) is at (-?\d+),(-?\d+)""".toRegex().matchEntire(this)?.let { match ->
        val (name, x, y) = match.destructured
        At(name, Pos(x.toInt(), y.toInt()))
    } ?: """([A-Z]+) is ([+-]?\d+),([+-]?\d+) from ([A-Z]+)""".toRegex().matchEntire(this)?.let { match ->
        val (name, dx, dy, reference) = match.destructured
        From(name, Pos(dx.toInt(), dy.toInt()), reference)
    } ?: """([A-Z]+) is between ([A-Z]+) and ([A-Z]+)""".toRegex().matchEntire(this)?.let { match ->
        val (name, first, second) = match.destructured
        Between(name, first, second)
    } ?: error("Invalid instruction: $this")
}
