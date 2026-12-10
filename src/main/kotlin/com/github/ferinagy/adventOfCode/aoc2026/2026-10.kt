package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.CharGrid
import com.github.ferinagy.adventOfCode.Coord2D
import com.github.ferinagy.adventOfCode.IntGrid
import com.github.ferinagy.adventOfCode.get
import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputText
import com.github.ferinagy.adventOfCode.searchGraph
import com.github.ferinagy.adventOfCode.set
import com.github.ferinagy.adventOfCode.singleStep
import com.github.ferinagy.adventOfCode.toCharGrid
import java.util.PriorityQueue
import kotlin.time.measureTime
import kotlin.time.measureTimedValue

fun main() {
    val input = readInputText(2026, "10-input")
    val test1 = readInputText(2026, "10-test1")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test1).println()
    measureTime {
        part2(input).println()
    }.println()
}

private fun part1(input: String): Long {
    val grids = input.split("\n\n").map { it.lines().toCharGrid() }

    return grids.fold(1) { a, g -> a * solve(g) }
}

private fun part2(input: String): Long {
    val grids = input.split("\n\n").map { it.lines().toCharGrid() }

    return grids.fold(1) { a, g -> a * solve2(g) }
}

private fun solve(grid: CharGrid): Long {
    val robots = mutableSetOf<Coord2D>()
    val shelters = mutableSetOf<Coord2D>()
    grid.xRange.forEach { x ->
        grid.yRange.forEach { y ->
            if (grid[x, y] == '@') robots += Coord2D(x, y)
            if (grid[x, y] == 'S') shelters += Coord2D(x, y)
        }
    }

    val dists = IntGrid(grid.width, grid.height, -1)
    robots.forEach { bfs(grid, it, dists) }

    return shelters.sumOf { dists[it].toLong() }
}

private fun bfs(grid: CharGrid, start: Coord2D, dists: IntGrid) {
    val queue = ArrayDeque<Coord2D>()
    queue += start
    dists[start] = 0
    while (queue.isNotEmpty()) {
        val next = queue.removeFirst()
        next.adjacent(false).filter { grid[it] != '#' && dists[it] == -1 }.forEach {
            queue.add(it)
            dists[it] = dists[next] + 1
        }
    }
}

private fun solve2(grid: CharGrid): Long {
    val robots = mutableListOf<Coord2D>()
    val shelters = mutableListOf<Coord2D>()
    grid.xRange.forEach { x ->
        grid.yRange.forEach { y ->
            if (grid[x, y] == '@') robots += Coord2D(x, y)
            if (grid[x, y] == 'S') shelters += Coord2D(x, y)
        }
    }

    val dists = IntGrid(grid.width, grid.height, -1)
    shelters.forEach { bfs(grid, it, dists) }

    return searchGraph<List<Coord2D>>(
        start = robots,
        isDone = { it == shelters },
        nextSteps = { rs ->
            val dirs = listOf(Coord2D(1, 0), Coord2D(0, 1), Coord2D(-1, 0), Coord2D(0, -1))
            dirs.mapTo(mutableSetOf()) { d -> rs.map { r -> if (grid[d + r] != '#') d + r else r } to 1 }
        },
        heuristic = { rs -> rs.maxOf { dists[it] } }
    ).toLong()
}
