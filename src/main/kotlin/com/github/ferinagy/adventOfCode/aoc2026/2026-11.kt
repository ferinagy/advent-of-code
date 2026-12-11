package com.github.ferinagy.adventOfCode.aoc2026

import com.github.ferinagy.adventOfCode.println
import com.github.ferinagy.adventOfCode.readInputLines
import kotlin.collections.plusAssign
import kotlin.math.max
import kotlin.math.min

fun main() {
    val input = readInputLines(2026, "11-input")
    val test1 = readInputLines(2026, "11-test1")

    println("Part1:")
    part1(test1).println()
    part1(input).println()

    println()
    println("Part2:")
    part2(test1).println()
    part2(input).println()
}

private fun part1(input: List<String>): Long {
    val instructions = parse(input)
    return instructions.fold(2026L) { acc, instr -> instr.process(acc) }
}

private fun part2(input: List<String>): Long {
    val instructions = parse(input)

    return instructions.reversed().fold(setOf(2026L..2026L)) { acc, instr ->
        acc.flatMapTo(mutableSetOf()) { instr.inverse(it) }
    }.sumOf { it.last - it.first + 1 }
}

private fun parse(input: List<String>): List<Instruction> = input.map { line ->
    val words = line.split(" ")

    var condition: Instruction.Condition? = null
    if (words.size > 5) {
        val cond = words[7]
        val num2 = words[8].toLong()
        condition = Instruction.Condition(num2, cond == ">")
    }

    if (words[3] == "+") {
        val num = words[4].toLong()
        Instruction.Add(num, condition)
    } else {
        val num = words[2].toLong()
        Instruction.Sub(num, condition)
    }
}

private sealed class Instruction {
    abstract fun process(input: Long): Long

    abstract fun inverse(input: LongRange): Set<LongRange>

    data class Condition(val num: Long, val higher: Boolean) {
        fun holds(input: Long) = (higher && input > num) || (!higher && input < num)
    }

    data class Add(val num: Long, val condition: Condition?) : Instruction() {
        override fun process(input: Long): Long {
            if (condition != null && !condition.holds(input)) return input

            return input + num
        }

        override fun inverse(input: LongRange): Set<LongRange> {
            val candidate = input.first - num..input.last - num
            return candidate.filterCandidates(input, condition)
        }
    }

    data class Sub(val num: Long, val condition: Condition?) : Instruction() {
        override fun process(input: Long): Long {
            if (condition != null && !condition.holds(input)) return input

            return num - input
        }

        override fun inverse(input: LongRange): Set<LongRange> {
            val candidate = num - input.last..num - input.first
            return candidate.filterCandidates(input, condition)
        }
    }
}

private fun LongRange.filterCandidates(input: LongRange, condition: Instruction.Condition?) = buildSet<LongRange> {
    if (condition == null) {
        this += this@filterCandidates
        return@buildSet
    }

    if (condition.higher) {
        this += max(first, condition.num + 1)..last
        this += input.first..min(condition.num, input.last)
    } else {
        this += first..min(condition.num - 1, last)
        this += max(condition.num, input.first)..input.last
    }
}.reduce()

private fun Set<LongRange>.reduce(): Set<LongRange> = buildSet<LongRange> {
    val list = this@reduce.filter { !it.isEmpty() }.sortedBy { it.first }
    var start = 0
    while (start < list.size) {
        var end = start
        while (end < list.size - 1 && list[end].last + 1 == list[end + 1].first) end++

        this += list[start].first..list[end].last
        start = end + 1
    }
}
