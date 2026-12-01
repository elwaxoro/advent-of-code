package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 1: Dusty Shed
 */
class Dec01 : PuzzleDayTester(1, 2026) {

    /**
     * contraptions, gizmos, and apparatuses
     */
    override fun part1(): Any = countThings(compareByDescending { it.value })

    /**
     * thingamabobs, thingamajigs, and screws
     */
    override fun part2(): Any = countThings(compareBy { it.value })

    private fun countThings(comparator: Comparator<Map.Entry<Int, Int>>): Long =
        loadToInt()
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedWith(comparator)
            .take(3)
            .fold(1L) { acc, entry -> acc * entry.key }
}
