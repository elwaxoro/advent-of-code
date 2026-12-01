package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 1: Dusty Shed
 */
class Dec01: PuzzleDayTester(1, 2026) {

    override fun part1(): Any = loadToInt().groupBy { it }.entries.sortedByDescending { it.value.size }.take(3).fold(1L) { a, b -> a * b.key }

    override fun part2(): Any = loadToInt().groupBy { it }.entries.sortedBy { it.value.size }.take(3).fold(1L) { a, b -> a * b.key }
}
