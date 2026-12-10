package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.Coord
import org.elwaxoro.advent.Dir
import org.elwaxoro.advent.PuzzleDayTester
import java.util.*

/**
 * Day 10: Icy Expanse
 */
class Dec10 : PuzzleDayTester(10, 2026) {

    override fun part1(): Any = loader().fold(1L) { acc, block -> acc * block.shortestPaths() }

    override fun part2(): Any = loader().fold(1L) { acc, block -> acc * block.shortestGroupPath() }

    /**
     * Invert the input so that 0,0 is bottom left
     *
     * Observations: input is blocks of mazes, each maze does not actually connect
     * Proved this by using the loader to flood fill each maze
     * Part 1 did a BFS to find the shortest path for each maze
     * Part 2, I added a pre-computed map of distances from each point in the maze to the shelter
     * THEN I realized I'm flood filling in the loader already, which is almost identical to the pre-computed map
     * Moved the distance map in here, then realized a distance map solves part 1 too
     * So really, part 1 now lives almost entirely in the loader
     */
    private fun loader() = load(delimiter = "\n\n").map { block ->
        val starts = mutableSetOf<Coord>()
        val shelters = mutableSetOf<Coord>()
        val walls = mutableSetOf<Coord>()

        block.split("\n").reversed().forEachIndexed { y, row ->
            row.forEachIndexed { x, d ->
                when (d) {
                    '#' -> walls.add(Coord(x, y))
                    '@' -> starts.add(Coord(x, y))
                    'S' -> shelters.add(Coord(x, y))
                    else -> Unit // ignore open space, just track walls, starts, and shelters
                }
            }
        }

        // partition the block into individual mazes
        // idea: for each start run a loop with a progress tracker. absorb open spaces into a new set, keep track of the shelter but explore until no more spaces are available
        // refactor: start with each shelter instead, flood fill the maze and generate a distance map at the same time
        val mazes = shelters.map { shelter ->
            var start: Coord? = null
            val queue = mutableListOf(shelter)
            val distances = buildMap {
                put(shelter, 0)
                while (queue.isNotEmpty()) {
                    val curr = queue.removeFirst()
                    val nextDist = getValue(curr) + 1
                    curr.neighbors().filter { it !in walls && it !in this }.forEach { neighbor ->
                        if (neighbor in starts) {
                            check(start == null) { "Found multiple starts in a maze" }
                            start = neighbor
                        }
                        put(neighbor, nextDist)
                        queue.add(neighbor)
                    }
                }
            }

            Maze(
                start = start ?: error("No start found for shelter $shelter"),
                shelter = shelter,
                walls = walls,
                distances = distances,
            )
        }

        Block(mazes)
    }

    private data class Block(
        val mazes: List<Maze>,
    ) {
        fun shortestPaths(): Int = mazes.sumOf { it.distances.getValue(it.start) }

        /**
         * Several false starts here
         * Started out tracking each robot separately: pick the farthest away and its next move, then move everyone together at once
         * this produced an infinite loop as two robots would move one closer and one father away at the same time, swapping farthest. then they'd move back. repeat.
         *
         * Next I tried a group BFS storing state as a list of all robot positions (List<Coord>). this caused an OOM due to exploding search space
         *
         * Finally swapped to A* which is BFS less-stupid brother
         * The heuristic function is the farthest robot's distance to its shelter
         * Sort the queue for minimum of (distance traveled + farthest robot) then by farthest robot
         */
        fun shortestGroupPath(): Int {
            val walls = mazes.first().walls // all mazes in a block share the same walls
            val starts = mazes.map { it.start }
            val shelters = mazes.map { it.shelter }
            val best = mutableMapOf(starts to 0)
            val queue = PriorityQueue(listOf(starts.toState(0)))

            while (queue.isNotEmpty()) {
                val (current, dist, _) = queue.poll()

                // Solution found: all robots have reached their shelters
                if (current == shelters)
                    return dist

                // blindly move all robots in all directions, keep new states
                // if state already exists, we've already been there but for cheaper
                Dir.entries.forEach { dir ->
                    val next = current.map { coord ->
                        coord.move(dir).takeUnless { it in walls } ?: coord
                    }
                    val nextDist = dist + 1
                    if (nextDist < (best[next] ?: Int.MAX_VALUE)) {
                        best[next] = nextDist
                        queue.add(next.toState(nextDist))
                    }
                }
            }
            error("No joint solution found for block")
        }

        private fun List<Coord>.toState(dist: Int): State = State(
            positions = this,
            dist = dist,
            remaining = indices.maxOf { i -> mazes[i].distances.getValue(this[i]) }
        )
    }

    private data class State(
        val positions: List<Coord>,
        val dist: Int, // total moves so far
        val remaining: Int, // estimated moves remaining (distance of furthest robot from its shelter)
    ) : Comparable<State> {
        val total = dist + remaining

        override fun compareTo(other: State): Int = compareValuesBy(this, other, { it.total }, { it.remaining })
    }

    private data class Maze(
        val start: Coord,
        val shelter: Coord,
        val walls: Set<Coord>,
        val distances: Map<Coord, Int>,
    )
}
