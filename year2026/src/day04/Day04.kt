package day04

import check
import readInput

fun main() {
    val testInput1 = readInput("2026", "Day04_test_1")
    val testInput2 = readInput("2026", "Day04_test_2")
    check(part1(testInput1), 16)
    check(part2(testInput2), 16)

    val input = readInput("2026", "Day04")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = input.sumOf { it.shortestInstruction().length }
private fun part2(input: List<String>) = input.joinToString("").shortestInstruction().length

private fun String.shortestInstruction(): String {
    val barcode = this
    outer@ for (n in (1..length)) {
        val instructions = barcode.take(n).toCharArray()
        for (i in barcode.indices) {
            val barcodeChar = barcode[i]
            val instruction = instructions[i % instructions.size]
            val matches = barcodeChar == '?' || barcodeChar == instruction
            if (!matches) {
                if (instruction == '?') {
                    instructions[i % instructions.size] = barcodeChar
                    continue
                }
                continue@outer
            }
        }
        return instructions.joinToString("")
    }
    return barcode
}

