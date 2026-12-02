package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 2: Fulminating Farmland
 */
class Dec02 : PuzzleDayTester(2, 2026) {

    private val waypoints = "roygbv"
    private val maxDist = 'r' + waypoints.drop(1).reversed()

    /**
     * Idea: build a distance lookup map, assuming part 2 will be something crazy
     * Idea 2: since part 2 doesn't need that at all, drop the lookup map and just use the distance calc every time
     */
    override fun part1(): Any = loader().distance()

    /**
     * Idea: starting with r, sort the string for maximum distance every time
     * then calculate the distance like part 1
     */
    override fun part2(): Any = loader().sortedBy { c -> maxDist.indexOf(c) }.distance()

    /**
     * Initial error: the route always starts at 'r' even if the first stop is 'r' that means go around the whole loop not travel 0
     */
    private fun loader() = ('r' + loadToString()).toList()

    private fun Iterable<Char>.distance(): Int = zipWithNext(::distanceTo).sum()

    private fun distanceTo(a: Char, b: Char): Int = (waypoints.indexOf(b) - waypoints.indexOf(a)).let { dist -> 
        dist.takeIf { it > 0 } ?: (dist + waypoints.length)
    }
}
