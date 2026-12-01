package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputLines

fun main() {
    val input = readInputLines(2026, "01-input")
    val test1 = readInputLines(2026, "01-test1")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test1).println()
    part2(input).println()
}

private fun part1(input: List<String>): Long {
    val counts = sortedSizes(input)
    return counts.take(3).result()
}

private fun part2(input: List<String>): Long {
    val counts = sortedSizes(input)
    return counts.takeLast(3).result()
}

private fun sortedSizes(input: List<String>): List<Pair<String, Int>> {
    val counts = input.groupingBy { it }.eachCount().toList().sortedByDescending { it.second }
    return counts
}

private fun List<Pair<String, Int>>.result(): Long = map { it.first.toLong() }.let { (a, b, c) -> a * b * c }
