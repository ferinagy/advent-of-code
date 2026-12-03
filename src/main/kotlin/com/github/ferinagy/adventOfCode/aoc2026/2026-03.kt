package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.BooleanGrid
import com.github.ferinagy.adventOfCode.Coord2D
import com.github.ferinagy.adventOfCode.contains
import com.github.ferinagy.adventOfCode.get
import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputLines
import com.github.ferinagy.adventOfCode.toBooleanGrid
import javax.swing.Spring.width
import kotlin.math.max
import kotlin.math.min
import kotlin.time.measureTime

fun main() {
    val input = readInputLines(2026, "03-input")
    val test1 = readInputLines(2026, "03-test1")
    val test2 = readInputLines(2026, "03-test2")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test2).println()
    measureTime {
        part2(input).println()
    }.println()
}

private fun part1(input: List<String>): Long {
    val grid = input.toBooleanGrid { it == '#' }
    var squares = 0L
    for (x in grid.xRange) {
        for (y in grid.yRange) {
            for (a in 1..min(grid.width - x - 1, grid.height - y - 1)) {
                if (grid[x, y] && grid[x + a, y] && grid[x, y + a] && grid[x + a, y + a]) squares++
            }
        }
    }
    return squares
}

private fun part2(input: List<String>): Long {
    val grid = input.toBooleanGrid { it == '#' }
    var squares = 0L
    for (x in grid.xRange) {
        for (y in grid.yRange) {
            if (!grid[x, y]) continue

            val max = max(grid.width - x - 1, grid.height - y - 1)
            for (dx in 1..max) {
                for (dy in 0..max) {
                    if (grid.check(x + dx, y + dy) && grid.check(x + dx - dy, y + dy + dx)
                        && grid.check(x - dy, y + dx)
                    ) squares++
                }
            }
        }
    }
    return squares
}

private fun BooleanGrid.check(x: Int, y: Int) = 0 <= x && x < width && 0 <= y && y < height && this[x, y]
