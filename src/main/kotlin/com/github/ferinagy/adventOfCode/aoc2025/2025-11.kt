package com.github.ferinagy.adventOfCode.aoc2025

import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputLines

fun main() {
    val input = readInputLines(2025, "11-input")
    val test1 = readInputLines(2025, "11-test1")
    val test2 = readInputLines(2025, "11-test2")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test2).println()
    part2(input).println()
}

private fun part1(input: List<String>): Long {
    val graph = parse(input)

    return dfs("you", "out", graph, mutableMapOf())
}

private fun part2(input: List<String>): Long {
    val graph = parse(input)

    return dfs2(start = "svr", end = "out", dac = false, fft = false, graph = graph, cache = mutableMapOf())
}

private fun parse(input: List<String>): Map<String, List<String>> = input.associate { line ->
    val (source, deststinations) = line.split(": ")
    source to deststinations.split(' ')
}

private fun dfs(start: String, end: String, graph: Map<String, List<String>>, cache: MutableMap<String, Long>): Long {
    if (start in cache) return cache[start]!!

    if (start == end) {
        cache[start] = 1
        return 1
    }

    return graph[start].orEmpty().sumOf { dfs(it, end, graph, cache) }.also { cache[start] = it }
}

private fun dfs2(
    start: String,
    end: String,
    dac: Boolean,
    fft: Boolean,
    graph: Map<String, List<String>>,
    cache: MutableMap<Triple<String, Boolean, Boolean>, Long>
): Long {
    val cacheKey = Triple(start, dac, fft)
    if (cacheKey in cache) return cache[cacheKey]!!

    if (start == end) {
        val result = if (dac && fft) 1L else 0L
        cache[cacheKey] = result
        return result
    }

    val nextDac = dac || start == "dac"
    val nextFft = fft || start == "fft"

    return graph[start].orEmpty().sumOf {
        dfs2(it, end, nextDac, nextFft, graph, cache)
    }.also { cache[cacheKey] = it }
}
