package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.PuzzleDayTester
import org.elwaxoro.advent.mergeAllOverlap
import org.elwaxoro.advent.overlap
import org.elwaxoro.advent.reflectFrom
import org.elwaxoro.advent.remove
import org.elwaxoro.advent.shift

/**
 * Day 11: Sprawling Warehouse
 */
class Dec11 : PuzzleDayTester(11, 2026) {

    override fun part1(): Any = loader().fold(2026L) { acc, inst -> inst.run(acc) }

    override fun part2(): Any = loader().reversed()
        .fold(listOf(2026L..2026L)) { ranges, inst -> ranges.flatMap(inst::invert).mergeAllOverlap() }
        .sumOf { it.last - it.first + 1 }

    private fun loader(): List<Instruction> = load().map { line ->
        val parts = line.remove("acc = ").split(" if acc ")
        val (math, invertMath) = parseMath(parts[0])
        val (trueRange, falseRange) = parseCompare(parts.getOrNull(1))
        Instruction(math, invertMath, trueRange, falseRange)
    }

    /**
     * Make two lambda functions for each instruction:
     * first one runs the math the normal way (part 1)
     * second one is inverted, so it accepts a range and provides the range of possible outcomes
     */
    private fun parseMath(expr: String): Pair<(Long) -> Long, (LongRange) -> LongRange> {
        val (left, op, right) = expr.split(" ")
        return when (op) {
            "+"  -> right.toLong().let { c -> ({ a: Long -> a + c }) to ({ r: LongRange -> r.shift(-c) }) }
            "-"  -> left.toLong().let  { c -> ({ a: Long -> c - a }) to ({ r: LongRange -> r.reflectFrom(c) }) }
            else -> error("Unknown math: $expr")
        }
    }

    /**
     * Figure out what ranges apply to the comparison: true range and false range
     * False range is nullable to handle when an instruction has no comparison, 
     * so this just returns the full Long range
     */
    private fun parseCompare(expr: String?): Pair<LongRange, LongRange?> {
        if (expr == null) 
            return (Long.MIN_VALUE..Long.MAX_VALUE) to null

        val (op, numStr) = expr.split(" ")
        val num = numStr.toLong()
        return when (op) {
            ">" -> ((num + 1)..Long.MAX_VALUE) to (Long.MIN_VALUE..num)
            "<" -> (Long.MIN_VALUE..<num) to (num..Long.MAX_VALUE)
            else -> error("Unknown compare: $expr")
        }
    }

    private data class Instruction(
        val math: (Long) -> Long,
        val invertMath: (LongRange) -> LongRange,
        val trueRange: LongRange,
        val falseRange: LongRange? = null
    ) {
        fun run(acc: Long): Long = if (acc in trueRange) math(acc) else acc

        fun invert(target: LongRange): List<LongRange> = listOfNotNull(
            falseRange?.overlap(target),
            invertMath(target).overlap(trueRange)
        )
    }
}
