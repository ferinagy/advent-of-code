package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputText

fun main() {
    val input = readInputText(2026, "05-input")
    val test1 = readInputText(2026, "05-test1")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test1).println()
    part2(input).println()
}

private fun part1(input: String): Long {
    val parsed = parse(input)

    var n = 0
    return setOf(0L).iterate(parsed) { ++n == 3 }.sum()
}

private fun part2(input: String): Long {
    val parsed = parse(input)
    var previous = setOf(0L)
    return setOf(0L).iterate(parsed) { current -> (current == previous).also { previous = current } }.sum()
}

private fun Set<Long>.iterate(instructions: List<Button>, done: (Set<Long>) -> Boolean): Set<Long> {
    val next = this.flatMap { prev -> instructions.map { it(prev) }.filter { it.toString().length <= 4 } }.toSet()
    if (done(next)) return next

    return next.iterate(instructions, done)
}

private typealias Button = (Long) -> Long

private fun parse(input: String): List<Button> {
    return input.split(' ').map { b ->
        val instr = b.drop(1).dropLast(1)

        val result: Button = when {
            instr == "bksp" -> { i -> i / 10 }
            instr == "oct" -> { i -> i.toOct() }
            instr.startsWith('*') -> { i -> i * instr.drop(1).toLong() }
            instr.startsWith('/') -> { i -> i / instr.drop(1).toLong() }
            instr.contains("->") -> { i ->
                val (a, b) = instr.split("->")
                i.toString().replace(a, b).toLong()
            }

            instr.all { it.isDigit() } -> { i -> i * 10 + instr.toLong() }
            else -> error("Invalid button '$instr'")
        }
        result
    }
}

private fun Long.toOct(): Long {
    if (this == 0L) return 0L

    val next = this / 8
    val rem = this % 8
    return next.toOct() * 10 + rem
}
