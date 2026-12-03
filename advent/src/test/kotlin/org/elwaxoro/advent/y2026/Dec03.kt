package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.Coord
import org.elwaxoro.advent.PuzzleDayTester
import org.elwaxoro.advent.combinations
import org.elwaxoro.advent.isSquare

/**
 * Day 3: Foggy Forest
 */
class Dec03: PuzzleDayTester(3, 2026) {

    /**
     * attempt 1: extend coordinate library with isSquare function that can check if a set of 4 coordinates form a real square (equal edges, equal diagonals)
     * totally works on the test input but runs forever on the actual input
     * loader().combinations(4).filter { quad -> quad.distinctBy { it.x }.size == 2 && quad.isSquare() }.toSet().size
     * 
     * attempt 2: for each row (matching y), grab every pair (combinations(2)) and invent the other 2 tree locations. if they're real trees then it's a real square
     * success!
     * 
     * attempt 3: refactor to use part2 code by getting all trees and throwing away the ones that have more than 2 distinct x (or y) coordinates (re-use checker from 1st attempt)
     */
    override fun part1(): Any = loader().allSquares().count { quad -> quad.distinctBy { it.x }.size == 2 }

    /**
     * adapt part 1 to grab every pair regardless of row, invent the other 2 trees (check in both directions, so 2 possible squares). if all 4 are real trees it's a real square
     * use sets for quick lookup and deduplication
     * from my input:
     * combinations(4) WAY too big at 133,740,103,315
     * combinations(2) not bad at 897,130
     */
    override fun part2(): Any = loader().allSquares().size

    private fun Set<Coord>.allSquares(): Set<Set<Coord>> =
        combinations(2)
            .flatMap { (tree1, tree2) ->
                sequenceOf(90, 270).map { deg ->
                    setOf(
                        tree1,
                        tree2,
                        tree2.rotate(deg, pivot = tree1),
                        tree1.rotate(-deg, pivot = tree2)
                    )
                }
            }
            .filter(::containsAll)
            .toSet()

    private fun loader(): Set<Coord> = load().flatMapIndexed { y, row -> 
        row.mapIndexedNotNull { x, ch ->
            Coord(x, y).takeIf { ch != '.' }
        }
    }.toSet()
}
