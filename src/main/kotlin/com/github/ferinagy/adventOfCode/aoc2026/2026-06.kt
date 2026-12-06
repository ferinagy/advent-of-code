package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.Coord2D
import com.github.ferinagy.adventOfCode.IntGrid
import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputLines
import kotlin.math.sqrt

fun main() {
    val input = readInputLines(2026, "06-input")
    val test1 = readInputLines(2026, "06-test1")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test1, Coord2D(11,20), Coord2D(10,22), Coord2D(12,20), 7).println()
    part2(input, Coord2D(47,30), Coord2D(29,59), Coord2D(56,35), 2026).println()
}

private fun part1(input: List<String>): Long {
    val graph = parseGraph(input)
    val grid = buildGrid(graph)
    val mid = grid.width / 2
    return grid[mid, mid].toLong()
}

private fun part2(input: List<String>, c1: Coord2D, c2: Coord2D, c3: Coord2D, needle: Int): String {
    val graph = parseGraph(input)
    val grid = buildGrid(graph)

    val globalDist = c2 - c1
    
    val g1 = grid.findCoord(1)!!
    val g2 = grid.findCoord(2)!!
    
    val gridDist = g2 - g1

    // maybe should handle rotation? 😬
    val qx = globalDist.x / gridDist.x
    val qy = globalDist.y / gridDist.y

    val gridNeedle = grid.findCoord(needle)!!
    val needleGridDist = gridNeedle - g1

    val newX = c1.x + qx * needleGridDist.x
    val newY = c1.y + qy * needleGridDist.y

    return "$newX,$newY"
}

private fun buildGrid(graph: Map<Int, Set<Int>>): IntGrid {
    val corners = graph.filter { it.value.size == 2 }.keys

    val start = corners.first()
    val ignore = setOf(graph[start]!!.first())
    val side = searchLine(graph, start, ignore)

    val squareSize = sqrt(graph.size.toFloat()).toInt()
    val grid = IntGrid(squareSize, squareSize, -1)
    side.forEachIndexed { x, i -> grid[x, 0] = i }

    val ignored = side.toMutableList()
    for (y in 1 until squareSize) {
        for (x in 0 until squareSize) {
            val above = grid[x, y - 1]
            val next = (graph[above]!! - ignored).single()
            grid[x, y] = next
            ignored += next
        }
    }
    return grid
}

private fun searchLine(graph: Map<Int, Set<Int>>, start: Int, ignore: Set<Int>): List<Int> {
    val next = graph[start]!! - ignore
    if (next.isEmpty()) return listOf(start)

    return listOf(start) + searchLine(graph, next.single(), ignore + ignore.flatMap { graph[it]!! })
}

private fun parseGraph(input: List<String>): Map<Int, Set<Int>> {
    val graph = mutableMapOf<Int, MutableSet<Int>>()
    input.forEach { line ->
        val (head, tail) = line.split('-')
        val start = head.toInt()
        val connections = tail.split(',').map { it.toInt() }.toSet()
        graph.getOrPut(start) { mutableSetOf() }.addAll(connections)
        connections.forEach {
            graph.getOrPut(it) { mutableSetOf() }.add(start)
        }
    }
    return graph
}

private fun IntGrid.findCoord(n: Int) = xRange.mapNotNull { x ->
    val y = yRange.find { y -> this[x, y] == n }
    if (y != null) Coord2D(x, y) else null
}.singleOrNull()