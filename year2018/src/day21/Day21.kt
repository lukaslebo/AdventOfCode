package day21

import readInput

fun main() {
    val input = readInput("2018", "Day21")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>): Int {
    val machine = input.parseMachine()

    val eqR0 = findEqWithR0(machine)
    val eqIp = machine.instructions.indexOf(eqR0)
    val cmpRegister = eqR0.values.first()

    while (machine.instructionPointer() in machine.instructions.indices) {
        val ip = machine.instructionPointer()

        if (ip == eqIp) {
            val candidate = machine.registers[cmpRegister]
            return candidate
        }

        machine.instructions[ip].execute(machine.registers)
        machine.incrementInstructionPointer()
    }

    error("Program terminated without hitting eqrr")
}

private fun part2(input: List<String>): Int {
    val machine = input.parseMachine()
    val eqR0 = findEqWithR0(machine)
    val eqIp = machine.instructions.indexOf(eqR0)
    val cmpRegister = eqR0.values.first()

    val seen = mutableSetOf<Int>()
    var lastUnique = -1

    while (machine.instructionPointer() in machine.instructions.indices) {
        val ip = machine.instructionPointer()
        if (ip == eqIp) {
            val v = machine.registers[cmpRegister]
            if (!seen.add(v)) {
                return lastUnique
            }
            lastUnique = v
        }
        machine.instructions[ip].execute(machine.registers)
        machine.incrementInstructionPointer()
    }

    error("Program terminated unexpectedly")
}

private fun findEqWithR0(machine: Machine) = machine.instructions.filterIsInstance<EqualsRegisterRegister>().first { it.values[1] == 0 }

private class Machine(
    val instructionPointerIndex: Int,
    val instructions: List<Operation>,
    val registers: MutableList<Int> = mutableListOf(0, 0, 0, 0, 0, 0),
) {
    fun instructionPointer() = registers[instructionPointerIndex]
    fun incrementInstructionPointer() {
        registers[instructionPointerIndex] = registers[instructionPointerIndex] + 1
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
