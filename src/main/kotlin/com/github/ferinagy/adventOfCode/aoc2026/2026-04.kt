package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputLines

fun main() {
    val input = readInputLines(2026, "04-input")
    val test1 = readInputLines(2026, "04-test1")
    val test2 = readInputLines(2026, "04-test2")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test2).println()
    part2(input).println()
}

private fun part1(input: List<String>): Long {
    return input.sumOf { countInstructions(it) }
}

private fun part2(input: List<String>): Long {
    return countInstructions(input.joinToString(separator = ""))
}

private fun countInstructions(input: String): Long {
    for(n in 1 .. input.length) {
        val chunks = input.chunked(n)
        val valid = (0..< n).all { i -> (chunks.map { it.getOrElse(i) { '?' } }.distinct() - '?').size <= 1 }
        if (valid) {
            return n.toLong()
        }
    }

    error("Invalid input")
}