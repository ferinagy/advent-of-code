package com.github.ferinagy.adventOfCode.aoc2025

import com.github.ferinagy.adventOfCode.BooleanGrid
import com.github.ferinagy.adventOfCode.Coord2D
import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputText
import java.util.BitSet

fun main() {
    val input = readInputText(2025, "12-input")
    val test1 = readInputText(2025, "12-test1")

    println("Part1:")
    part1(test1).println()
    part1(input).println()
}

private fun part1(input: String): Long {
    val parts = input.split("\n\n")
    val shapes = parts.dropLast(1)
    val areas = parts.last()

    val possibleShapes = shapes.map { s ->
        val shape = s.lines().drop(1).map { it.toList() }
        options(shape)
    }

    val cases = areas.lines().map { line ->
        val regex = """(\d+)x(\d+): (\d+(:? \d+)*)""".toRegex()
        val (w, h, b) = regex.matchEntire(line)!!.destructured

        val width = w.toInt()
        val height = h.toInt()
        val boxes = b.split(' ').map(String::toInt)
        Triple(width, height, boxes)
    }

    val boxSizes = possibleShapes.map {
        it.first().sumOf {
            it.count { it == '#' }
        }
    }

    val possibleCases = cases.filter { (w, h, boxes) ->
        val total = boxes.indices.sumOf { index ->
            boxes[index] * boxSizes[index]
        }
        total <= w * h
    }

    return possibleCases.count { case ->
        val (width, height, boxes) = case

        val grid = BooleanGrid(width, height, false)

        canFit(grid, possibleShapes, boxes, mutableSetOf())
    }.toLong()
}

private fun canFit(
    grid: BooleanGrid,
    shapes: List<List<Shape>>,
    remaining: List<Int>,
    visited: MutableSet<Pair<BitSet, List<Int>>>,
): Boolean {
    if (grid.bitSet to remaining in visited) return false

    visited += grid.bitSet to remaining

    if (remaining.all { it == 0 }) return true

    val shapeIndex = remaining.indices.first { remaining[it] != 0 }
    val nextShape = shapes[shapeIndex]
    val newRemaining = remaining.mapIndexed { index, i -> if (index == shapeIndex) i-1 else i }
    nextShape.forEach { shape ->
        for (x in 0 .. grid.width - shape.first().size) {
            for (y in 0 .. grid.height - shape.size) {
                if (!intersects(shape, Coord2D(x, y), grid)) {
                    grid.setShape(shape, x, y, true)
                    if (canFit(grid, shapes, newRemaining, visited)) return true

                    grid.setShape(shape, x, y, false)
                }
            }
        }
    }

    return false
}

private fun BooleanGrid.setShape(shape: Shape, x: Int, y: Int, value: Boolean) {
    shape.forEachIndexed { y1, row ->
        row.forEachIndexed { x1, ch ->
            if (ch == '#') {
                this[x + x1, y + y1] = value
            }
        }
    }
}

private fun intersects(
    shape: Shape,
    position: Coord2D,
    grid: BooleanGrid,
): Boolean {
    shape.forEachIndexed { y, row ->
        row.forEachIndexed { x, ch ->
            if (ch == '#' && grid[position.x + x, position.y + y]) return true
        }
    }
    return false
}

private typealias Shape = List<List<Char>>

private fun options(shape: Shape) = buildSet<Shape> {
    this += shape

    val r1 = shape.rotate()
    val r2 = r1.rotate()
    val r3 = r2.rotate()

    this += r1
    this += r2
    this += r3
    this += shape.flip()
    this += r1.flip()
    this += r2.flip()
    this += r3.flip()
}.toList()

private fun Shape.rotate(): Shape {
    val width = first().size
    val height = size
    return List(width) { y ->
        List(height) { x ->
            this[height - x - 1][y]
        }
    }
}

private fun Shape.flip(): Shape {
    val width = first().size
    val height = size
    return List(height) { y ->
        List(width) { x ->
            this[y][width - x - 1]
        }
    }
}
