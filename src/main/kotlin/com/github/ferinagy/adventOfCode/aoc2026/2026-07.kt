package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputLines
import java.math.BigDecimal

fun main() {
    val input = readInputLines(2026, "07-input")
    val test1 = readInputLines(2026, "07-test1")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(input).println()
}

private fun part1(input: List<String>): String {
    val nodes = input.map {
        val (node, rule) = it.split(' ', limit = 2)
        node to rule
    }

    return solve(nodes, "SHOVEL")
}

private fun part2(input: List<String>): String {
    val nodes = input.map {
        val (node, rule) = it.split(' ', limit = 2)
        node to rule
    }

    return solve(nodes, "X")
}

private fun solve(
    graph: List<Pair<String, String>>,
    end: String,
): String {
    val unknowns = mutableListOf<String>()
    graph.forEach { (key, value) ->
        unknowns += key
        val match = regex.matchEntire(value)!!

        when {
            match.groupValues[4].isNotEmpty() -> {
                unknowns += match.groupValues[7]
            }

            match.groupValues[8].isNotEmpty() -> {
                unknowns += match.groupValues[9]
                unknowns += match.groupValues[10]
            }
        }
    }
    val vars = unknowns.distinct()
    val indices = vars.withIndex().associate { (index, value) -> value to index }
    val tableX = mutableListOf<List<BigDecimal>>()
    val tableY = mutableListOf<List<BigDecimal>>()

    graph.forEach { (key, value) ->
        val match = regex.matchEntire(value)!!
        val rowX = MutableList(vars.size + 1) { BigDecimal.ZERO }
        val rowY = MutableList(vars.size + 1) { BigDecimal.ZERO }
        tableX += rowX
        tableY += rowY

        when {
            match.groupValues[1].isNotEmpty() -> {
                val a = match.groupValues[2].toInt()
                val b =  match.groupValues[3].toInt()

                rowX[indices[key]!!] = BigDecimal.ONE
                rowX[indices.size] = a.toBigDecimal()
                rowY[indices[key]!!] = BigDecimal.ONE
                rowY[indices.size] = b.toBigDecimal()
            }

            match.groupValues[4].isNotEmpty() -> {
                val a = match.groupValues[5].toInt()
                val b = match.groupValues[6].toInt()
                val other = match.groupValues[7]

                rowX[indices[key]!!] = BigDecimal.ONE
                rowX[indices[other]!!] = -BigDecimal.ONE
                rowX[indices.size] = a.toBigDecimal()

                rowY[indices[key]!!] = BigDecimal.ONE
                rowY[indices[other]!!] = -BigDecimal.ONE
                rowY[indices.size] = b.toBigDecimal()
            }

            match.groupValues[8].isNotEmpty() -> {
                val a = match.groupValues[9]
                val b = match.groupValues[10]

                rowX[indices[key]!!] = -BigDecimal.TWO
                rowX[indices[a]!!] += BigDecimal.ONE
                rowX[indices[b]!!] += BigDecimal.ONE

                rowY[indices[key]!!] = -BigDecimal.TWO
                rowY[indices[a]!!] += BigDecimal.ONE
                rowY[indices[b]!!] += BigDecimal.ONE
            }

            else -> error("unknown rule: $value")
        }
    }

    val reducedX = reduce(tableX)
    val reducedY = reduce(tableY)
    val x = getVar(reducedX, indices, end)
    val y = getVar(reducedY, indices, end)
    return "$x,$y"
}

private fun getVar(
    table: List<List<BigDecimal>>,
    indices: Map<String, Int>,
    varName: String
): BigDecimal {

    val varIndex = indices[varName]!!
    val row = table.indexOfFirst { row -> row.dropLast(1).indices.all { (it == varIndex && row[it] != BigDecimal.ZERO) || (it != varIndex && row[it] == BigDecimal.ZERO) } }
    if (row == -1) {
        error("no solution found for $varName")
    }

    val c = table[row].last()
    val q = table[row][varIndex]

    if (c % q != BigDecimal.ZERO) error("no integer solution found: ${q}$varName = $c")
    val result = c / q

    return result
}

private fun reduce(table: List<List<BigDecimal>>): List<List<BigDecimal>> {
    val mutable = table.map { it.toMutableList() }.toMutableList()

    var rowIndex = 0
    for (colIndex in 0 ..< mutable.first().lastIndex) {
        val r1 = mutable.indexOfFirst { row -> row[colIndex] != BigDecimal.ZERO && (0..<colIndex).all { row[it] == BigDecimal.ZERO } }
        if (r1 == -1) continue

        val s = mutable[rowIndex]
        mutable[rowIndex] = mutable[r1]
        mutable[r1] = s

        for (i in rowIndex + 1..mutable.lastIndex) {
            if (mutable[i][colIndex] != BigDecimal.ZERO) {
                val q1 = mutable[rowIndex][colIndex]
                val q2 = mutable[i][colIndex]
                for (j in mutable[i].indices) {
                    mutable[i][j] = mutable[i][j] * q1 - mutable[rowIndex][j] * q2
                }
            }
        }
        rowIndex++
    }

    for (rowIndex in mutable.lastIndex downTo 0) {
        val colIndex = mutable[rowIndex].indexOfFirst { it != BigDecimal.ZERO }
        if (colIndex == -1) continue

        for (i in 0..<rowIndex) {
            if (mutable[i][colIndex] != BigDecimal.ZERO) {
                val q1 = mutable[rowIndex][colIndex]
                val q2 = mutable[i][colIndex]
                for (j in mutable[i].indices) {
                    mutable[i][j] = mutable[i][j] * q1 - mutable[rowIndex][j] * q2
                }
            }
        }
    }

    return mutable
}

private val regex = """(is at (\d+),(\d+))|(is (.\d+),(.\d+) from (\w+))|(is between (\w+) and (\w+))""".toRegex()