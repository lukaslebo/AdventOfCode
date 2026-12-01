package day19

import kotlin.math.sqrt
import check
import readInput

private const val debug = false

fun main() {
    val testInput = readInput("2018", "Day19_test")
    check(part1(testInput), 7)

    val input = readInput("2018", "Day19")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>): Int {
    val machine = input.parseMachine()
    machine.runProgramToCompletion()
    return machine.registers.first()
}

private fun part2(input: List<String>): Long {
    val machine = input.parseMachine()
    machine.registers[0] = 1

    if (debug) {
        val debugMachine = input.parseMachine()
        debugMachine.runProgramToCompletion(maxOperations = 10000, debug = true)
    }

    val loopStartIp = 1
    val targetRegister = 2

    while (machine.instructionPointer() in machine.instructions.indices && machine.instructionPointer() != loopStartIp) {
        machine.instructions[machine.instructionPointer()].execute(machine.registers)
        machine.incrementInstructionPointer()
    }

    val n = machine.registers[targetRegister].toLong()
    return sumOfDivisors(n)
}

private fun sumOfDivisors(n: Long): Long {
    var sum = 0L
    var d = 1L
    val limit = sqrt(n.toDouble()).toLong()
    while (d <= limit) {
        if (n % d == 0L) {
            sum += d
            val other = n / d
            if (other != d) sum += other
        }
        d++
    }
    return sum
}

private class Machine(
    val instructionPointerIndex: Int,
    val instructions: List<Operation>,
    val registers: MutableList<Int> = mutableListOf(0, 0, 0, 0, 0, 0),
) {
    fun instructionPointer() = registers[instructionPointerIndex]
    fun incrementInstructionPointer() {
        registers[instructionPointerIndex] = registers[instructionPointerIndex] + 1
    }

    fun runProgramToCompletion(maxOperations: Int = Int.MAX_VALUE, debug: Boolean = false) {
        var operations = 0
        while (instructionPointer() in instructions.indices && operations < maxOperations) {
            instructions[instructionPointer()].execute(registers)
            incrementInstructionPointer()
            operations++
            if (debug) {
                println("ip ${instructionPointer()}: $registers")
            }
        }
    }
}

private fun interface Operation {
    fun execute(registers: MutableList<Int>)

    companion object {
        fun create(command: String, values: List<Int>) = when (command) {
            "addr" -> AddRegister(values)
            "addi" -> AddImmediate(values)
            "mulr" -> MultiplyRegister(values)
            "muli" -> MultiplyImmediate(values)
            "banr" -> BitwiseAndRegister(values)
            "bani" -> BitwiseAndImmediate(values)
            "borr" -> BitwiseOrRegister(values)
            "bori" -> BitwiseOrImmediate(values)
            "setr" -> AssignRegister(values)
            "seti" -> AssignImmediate(values)
            "gtir" -> GreaterThanImmediateRegister(values)
            "gtri" -> GreaterThanRegisterImmediate(values)
            "gtrr" -> GreaterThanRegisterRegister(values)
            "eqir" -> EqualsImmediateRegister(values)
            "eqri" -> EqualsRegisterImmediate(values)
            "eqrr" -> EqualsRegisterRegister(values)
            else -> error("unsupported operation $this")
        }
    }
}

private class AddRegister(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = registers[values[0]] + registers[values[1]]
    }
}

private class AddImmediate(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = registers[values[0]] + values[1]
    }
}

private class MultiplyRegister(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = registers[values[0]] * registers[values[1]]
    }
}

private class MultiplyImmediate(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = registers[values[0]] * values[1]
    }
}

private class BitwiseAndRegister(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = registers[values[0]] and registers[values[1]]
    }
}

private class BitwiseAndImmediate(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = registers[values[0]] and values[1]
    }
}

private class BitwiseOrRegister(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = registers[values[0]] or registers[values[1]]
    }
}

private class BitwiseOrImmediate(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = registers[values[0]] or values[1]
    }
}

private class AssignRegister(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = registers[values[0]]
    }
}

private class AssignImmediate(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = values[0]
    }
}

private class GreaterThanImmediateRegister(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = if (values[0] > registers[values[1]]) 1 else 0
    }
}

private class GreaterThanRegisterImmediate(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = if (registers[values[0]] > values[1]) 1 else 0
    }
}

private class GreaterThanRegisterRegister(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = if (registers[values[0]] > registers[values[1]]) 1 else 0
    }
}

private class EqualsImmediateRegister(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = if (values[0] == registers[values[1]]) 1 else 0
    }
}

private class EqualsRegisterImmediate(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = if (registers[values[0]] == values[1]) 1 else 0
    }
}

private class EqualsRegisterRegister(val values: List<Int>) : Operation {
    override fun execute(registers: MutableList<Int>) {
        registers[values[2]] = if (registers[values[0]] == registers[values[1]]) 1 else 0
    }
}

private fun List<String>.parseMachine(): Machine {
    val instructionPointerIndex = first().removePrefix("#ip ").toInt()
    val operations = drop(1).map { line ->
        val parts = line.split(" ")
        Operation.create(parts.first(), parts.drop(1).map { it.toInt() })
    }
    return Machine(
        instructionPointerIndex = instructionPointerIndex,
        instructions = operations,
    )
}
