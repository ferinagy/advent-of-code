package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputLines

fun main() {
    val input = readInputLines(2026, "08-input")
    val test1 = readInputLines(2026, "08-test1")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test1).println()
    part2(input).println()
}

private fun part1(input: List<String>): String {
    val seed = input[0].split(' ').last()
    val start = input[1].split(' ').last().toInt().toLong()
    val length = input[2].split(' ').last().toInt()

    return generatePassword(seed, start, length)
}

private fun part2(input: List<String>): String {
    val seed = input[0].split(' ').last()
    val start = input[1].split(' ').last().toInt() + 100000000000000
    val length = input[2].split(' ').last().toInt()

    return generatePassword(seed, start, length)
}

private fun generatePassword(seed: String, start: Long, length: Int): String {
    return (start..<start + length).joinToString("") { getCharAt(seed, it - 1).toString() }
}

private fun getCharAt(seed: String, index: Long): Char {
    if (index < seed.length) {
        return seed[index.toInt()]
    }

    var n = 0L
    var len = seed.length.toLong()
    while (len <= index) {
        n++
        len += n
    }
    val inGroup = index - len + n
    val newIndex = n - 1 + (n - 1 - inGroup)

    return getCharAt(seed, newIndex)
}
