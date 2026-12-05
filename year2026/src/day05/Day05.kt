package day05

import check
import readInput

fun main() {
    val testInput = readInput("2026", "Day05_test")
    check(part1(testInput), 4268)
    check(part2(testInput), 35332647)

    val input = readInput("2026", "Day05")
    println(part1(input))
    println(part2(input))
}

private fun part1(input: List<String>) = input.parseButtons().possibleNumbersAfterPresses(3).sum()
private fun part2(input: List<String>) = input.parseButtons().possibleNumbersWithScreenLimit(4).sum()

private fun interface ButtonEffect {
    fun press(display: String): String
}

private data class Button(val button: String, val effect: ButtonEffect) {
    fun press(display: String): String = effect.press(display)
}

private fun List<Button>.possibleNumbersAfterPresses(presses: Int): Set<Int> {
    val result = mutableSetOf<Int>()
    val queue = ArrayDeque<Pair<String, Int>>()
    queue += "0" to presses
    while (queue.isNotEmpty()) {
        val (display, n) = queue.removeFirst()
        if (n == 0) {
            result += display.toInt()
            continue
        }
        for (button in this) {
            queue += button.press(display) to (n - 1)
        }
    }
    return result
}

private fun List<Button>.possibleNumbersWithScreenLimit(limit: Int): Set<Int> {
    val result = mutableSetOf<Int>()
    val queue = ArrayDeque<String>()
    queue += "0"
    while (queue.isNotEmpty()) {
        val display = queue.removeFirst()
        val num = display.toInt()
        if (num in result) continue
        result += num

        for (button in this) {
            val nextDisplay = button.press(display)
            if (nextDisplay.length <= limit) {
                queue += nextDisplay
            }
        }
    }
    return result
}

private fun String.parseButton(): Button {
    val effect: ButtonEffect = when {
        matches("\\[(\\d+)\\]".toRegex()) -> ButtonEffect { it + drop(1).dropLast(1).toInt() }
        matches("\\[\\*(\\d+)\\]".toRegex()) -> ButtonEffect { (it.toInt() * drop(2).dropLast(1).toInt()).toString() }
        matches("\\[/(\\d+)\\]".toRegex()) -> ButtonEffect { (it.toInt() / drop(2).dropLast(1).toInt()).toString() }
        matches("\\[(\\d+)->(\\d+)\\]".toRegex()) -> ButtonEffect {
            val (a, b) = drop(1).dropLast(1).split("->")
            it.replace(a, b)
        }

        this == "[oct]" -> ButtonEffect { it.toInt().toString(8) }
        this == "[bksp]" -> ButtonEffect { it.dropLast(1).ifEmpty { "0" } }
        else -> error("unsuporrted button effect: $this")
    }
    return Button(this, effect)
}

private fun List<String>.parseButtons() = first().split(" ").map { it.parseButton() }
