package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputText

fun main() {
    val input = readInputText(2026, "02-input")

    println("Part1:")
    part1("obbvb").println()
    part1("roygbv").println()
    part1("vbgyor").println()
    part1("vvvvvv").println()
    part1(input).println()

    println()
    println("Part2:")
    part2("rybryb").println()
    part2("vrvbvg").println()
    part2("groovyyoyo").println()
    part2("roygbvroygbvroygbv").println()
    part2(input).println()
}

private fun part1(input: String): Long = solve(input)

private fun part2(input: String): Long {
    val sortingIndex = ("r" + colors.drop(1).reversed()).withIndex().associate { (i, c) -> c to i }
    val sorted = input.groupingBy { it }.eachCount().toList().sortedBy { sortingIndex[it.first] }
    val transformed = sorted.joinToString(separator = "") { it.first.toString().repeat(it.second) }

    return solve(transformed)
}

private fun solve(input: String): Long {
    var dist = 0L
    var current = 'r'
    input.forEach { color ->
        dist += dists[current]!![color]!!
        current = color
    }

    return dist
}

private const val colors = "roygbv"

private val dists = colors.mapIndexed { i1, c1 ->
    c1 to colors.mapIndexed { i2, c2 -> c2 to (1 + (i2 - i1 - 1).mod(colors.length)) }.toMap()
}.toMap()