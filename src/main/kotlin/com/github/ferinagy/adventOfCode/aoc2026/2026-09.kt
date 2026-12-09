package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.CharGrid
import com.github.ferinagy.adventOfCode.Coord2D
import com.github.ferinagy.adventOfCode.contains
import com.github.ferinagy.adventOfCode.get
import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputLines
import com.github.ferinagy.adventOfCode.set
import com.github.ferinagy.adventOfCode.toCharGrid

fun main() {
    val input = readInputLines(2026, "09-input")
    val test1 = readInputLines(2026, "09-test1")
    val test2 = readInputLines(2026, "09-test2")

    println("Part1:")
    part1(test1).println()
    part1(test2).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test1).println()
    part2(test2).println()
    part2(input).println()
}

private fun part1(input: List<String>): Long {
    val grid = input.toCharGrid()

    findFixed(grid)

    return calculateTime(grid)
}

private fun part2(input: List<String>): Long {
    val grid = input.toCharGrid()

    while (grid.any { it == '.' }) {
        extendSegments(grid)

        findFixed(grid)
    }

    return calculateTime(grid)
}

private fun findFixed(grid: CharGrid) {
    do {
        var changed = false

        for (x in grid.xRange) {
            for (y in grid.yRange) {
                val pos = Coord2D(x, y)
                if (grid[pos] != '.') { continue }

                val blocked = grid.getBlocked(pos)
                val connected = grid.getConnected(pos)
                if (blocked.size == 2) {
                    grid[pos] = newConnection(dirs - blocked)
                    changed = true
                } else if (connected.size == 2) {
                    grid[pos] = newConnection(connected)
                    changed = true
                }
            }
        }
    } while (changed)
}

private fun extendSegments(grid: CharGrid) {
    grid.findSegments()
        .filter { it.size != 1 }
        .map { seg -> grid.findNext(seg.first()) to grid.findNext(seg.last()) }
        .filter { (n1, n2) -> (n1 - n2).manhattanDist == 1 }
        .forEach { (s1, s2) ->
            val b1 = grid.getBlocked(s1) + (s2 - s1)
            if (b1.size == 2) {
                grid[s1] = newConnection(dirs - b1)
            }

            val b2 = grid.getBlocked(s2) + (s1 - s2)
            if (b2.size == 2) {
                grid[s2] = newConnection(dirs - b2)
            }
        }
}

private fun CharGrid.findNext(pos: Coord2D) = pos + (this[pos].connections() - getConnected(pos)).single()

private fun CharGrid.findSegments(): List<List<Coord2D>> = buildList {
    val visited = mutableSetOf<Coord2D>()
    for (x in xRange) {
        for (y in yRange) {
            val pos = Coord2D(x, y)
            if (get(pos) != '.' && get(pos) != '#' && pos !in visited) {
                val s = getSegment(pos)
                visited += s
                this += s
            }
        }
    }
}

private fun CharGrid.getSegment(pos: Coord2D): List<Coord2D> = buildList {
    var (d1, d2) = get(pos).connections()
    var current = pos
    while (get(current + d1) != '.' && current + d1 != pos) {
        addFirst(current + d1)
        current += d1
        d1 = (get(current).connections() - d1.opposite).single()
    }
    add(pos)
    current = pos
    while (get(current + d2) != '.' && current + d2 != pos) {
        add(current + d2)
        current += d2
        d2 = (get(current).connections() - d2.opposite).single()
    }
}

private fun calculateTime(grid: CharGrid): Long = grid.xRange.sumOf { x ->
    grid.yRange.sumOf { y ->
        val positionFactor = 1L + x * 1000 + y
        val time = when (grid[Coord2D(x, y)]) {
            '#' -> 0
            '.' -> 0
            'F' -> 5
            'L' -> 11
            'J' -> 13
            '7' -> 7
            '|' -> 2
            '-' -> 3
            else -> error("Unrecognized char: $grid")
        }
        positionFactor * time
    }
}

private fun newConnection(connected: Set<Coord2D>) = when (connected) {
    setOf(up, left) -> 'J'
    setOf(up, right) -> 'L'
    setOf(up, down) -> '|'
    setOf(left, right) -> '-'
    setOf(left, down) -> '7'
    setOf(right, down) -> 'F'
    else -> error("Weird connection: $connected")
}

private fun Char.connections() = when (this) {
    '#' -> emptyList()
    '.' -> emptyList()
    'F' -> listOf(right, down)
    'L' -> listOf(right, up)
    'J' -> listOf(left, up)
    '7' -> listOf(left, down)
    '|' -> listOf(up, down)
    '-' -> listOf(left, right)
    else -> error("Unrecognized char: $this")
}

private fun CharGrid.getBlocked(pos: Coord2D): Set<Coord2D> = dirs.filterTo(mutableSetOf()) {
    val c = pos + it
    c !in this || (get(c) != '.' && it.opposite !in get(c).connections())
}

private fun CharGrid.getConnected(pos: Coord2D): Set<Coord2D> = dirs.filterTo(mutableSetOf()) {
    val c = pos + it
    c in this && get(c) != '.' && it.opposite in get(c).connections()
}

private val left = Coord2D(-1, 0)
private val right = Coord2D(1, 0)
private val up = Coord2D(0, -1)
private val down = Coord2D(0, 1)
private val dirs = setOf(up, left, right, down)

private val Coord2D.opposite get() = Coord2D(-x, -y)
