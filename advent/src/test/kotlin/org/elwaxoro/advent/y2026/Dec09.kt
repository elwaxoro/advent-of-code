package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.Coord
import org.elwaxoro.advent.Dir
import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 9: Peaceful Parlor
 */
class Dec09 : PuzzleDayTester(9, 2026) {

    override fun part1(): Any = loader().toMutableMap().apply { grow() }.score()

    override fun part2(): Any = loader().let { board ->
        solve(board, board.count { it.value != Tile.BLOCKED })?.score() ?: error("No solution found")
    }

    /**
     * This is almost all of part 1, refactored for use in part 2
     * Grows only by placing fully-constrained pipes/traces
     * Returns false if it hits an invalid state
     * Returns true once it's grown everywhere it can and is now stuck/complete
     */
    private fun MutableMap<Coord, Tile>.grow(): Boolean {
        var progress = true
        while (progress) {
            progress = false
            for (openCoord in filterValues { it == Tile.OPEN }.keys) {
                val (connectable, required) = neighborPipes(openCoord)
                when {
                    required.size > 2 || connectable.size < 2 -> return false
                    required.size == 2 -> {
                        this[openCoord] = openCoord.pipeFor(required)
                        progress = true
                    }

                    connectable.size == 2 -> {
                        this[openCoord] = openCoord.pipeFor(connectable)
                        progress = true
                    }
                }
            }
        }
        return true
    }

    /**
     * Part 2: solve the entire board with recursive DFS
     */
    private fun solve(board: Map<Coord, Tile>, targetSize: Int): Map<Coord, Tile>? {
        val current = board.toMutableMap()

        // failure cases: growing caused a bad board or created a mini loop
        if (!current.grow() || current.hasMiniLoop(targetSize)) return null

        // success case! the board is entirely filled
        val open = current.filterValues { it == Tile.OPEN }.keys
        if (open.isEmpty()) return current

        // recursion case: pick any one of the open tiles with the fewest choices, then recurse with each choice
        val (targetCoord, targetPipes) = open
            .map { it to current.validPipesFor(it) }
            .minBy { it.second.size }

        // either returns a solved board or null (if it couldn't find any valid solutions)
        return targetPipes.firstNotNullOfOrNull { pipe ->
            solve(current + (targetCoord to pipe), targetSize)
        }
    }

    /**
     * After finding a "valid" solution that wasn't right,
     * what I actually found was a solution with a couple of smaller disconnected loops
     * this looks for those early
     */
    private fun Map<Coord, Tile>.hasMiniLoop(targetSize: Int): Boolean {
        val visited = mutableSetOf<Coord>()
        // check every single tile on the board
        for ((start, tile) in this) {
            // skip the ones already checked, or '.' and '#'
            if (!tile.isPipe || start in visited) continue

            var curr: Coord? = start
            var prev: Coord? = null
            var loopSize = 0

            while (curr != null) {
                val currTile = getValue(curr)

                // not a loop, bail
                if (!currTile.isPipe) break

                // got back to the start, so this is a loop
                // it's a "mini loop" if the loop size is less than the target size (everything filled in except blocks)
                if (curr == start && prev != null) {
                    return loopSize != targetSize
                }

                // defensive check
                if (curr in visited) break

                visited.add(curr)
                loopSize++

                // pipes only go in 2 directions, prev is one of them, go to the other one
                val next = currTile.dirs.map { curr.move(it) }.firstOrNull { it != prev }
                prev = curr
                curr = next
            }
        }
        return false
    }

    /**
     * Given a Coord and the board, find the pipes (tiles) this Coord could be
     */
    private fun Map<Coord, Tile>.validPipesFor(coord: Coord): List<Tile> {
        val (connectable, required) = neighborPipes(coord)
        val connectableDirs = connectable.map { coord.dirTo(it) }.toSet()
        val requiredDirs = required.map { coord.dirTo(it) }.toSet()

        return Tile.PIPES.filter { pipe ->
            pipe.dirs.containsAll(requiredDirs) && connectableDirs.containsAll(pipe.dirs)
        }
    }

    /**
     * Given a Coord and the board, find neighboring Coords that are connectable or required pipes
     * Required pipes are Coord+Tile where any choice for this coord MUST connect to it
     * 2 Required pipes means this Coord can only be one thing: the pipe that connects the two
     * 3+ Required pipes means the board is bad
     * Connectible Coords could be a pipe or '.'
     */
    private fun Map<Coord, Tile>.neighborPipes(coord: Coord): Pair<Set<Coord>, Set<Coord>> {
        val connectable = coord.neighbors()
            .filter { n -> this[n]?.let { coord.isConnectable(n, it) } == true }
            .toSet()
        val required = connectable.filter { this[it]?.isPipe == true }.toSet()
        return connectable to required
    }

    /**
     * Given 2 targets connecting to this Coord, figure out what pipe connects them
     */
    private fun Coord.pipeFor(targets: Set<Coord>): Tile =
        Tile.fromDirs(targets.map { dirTo(it) }.toSet())

    /**
     * A coord + tile can be connected to if it's open or if one of its ends lines up
     */
    private fun Coord.isConnectable(that: Coord, thatTile: Tile): Boolean =
        thatTile == Tile.OPEN || that.dirTo(this) in thatTile.dirs

    /**
     * Refactored to use the Tile helper class
     */
    private fun Map<Coord, Tile>.score(): Long =
        entries.sumOf { (coord, tile) ->
            val coordScore = 1 + coord.y + (coord.x * 1000L)
            coordScore * tile.score
        }

    private fun loader(): Map<Coord, Tile> = load().flatMapIndexed { y, row ->
        row.mapIndexed { x, c -> Coord(x, y) to Tile.fromChar(c) }
    }.toMap()


    /**
     * After multiple refactors, I've just smashed all the tile things into one class
     * Note: my Coord/Dir helper classes assume north is +y with 0,0 being bottom left
     * this puzzle needed 0,0 to be top left, so N and S are swapped here
     */
    private enum class Tile(val symbol: Char, val score: Int, val dirs: Set<Dir> = emptySet()) {
        OPEN('.', 0),
        BLOCKED('#', 0),
        VERTICAL('|', 2, setOf(Dir.N, Dir.S)),
        HORIZONTAL('-', 3, setOf(Dir.E, Dir.W)),
        CORNER_F('F', 5, setOf(Dir.E, Dir.N)),
        CORNER_7('7', 7, setOf(Dir.N, Dir.W)),
        CORNER_L('L', 11, setOf(Dir.E, Dir.S)),
        CORNER_J('J', 13, setOf(Dir.S, Dir.W));

        // pipes are tiles that can connect in 2 directions
        val isPipe: Boolean get() = dirs.isNotEmpty()

        companion object {
            val PIPES = entries.filter { it.isPipe }
            private val BY_SYMBOL = entries.associateBy { it.symbol }
            private val BY_DIRS = PIPES.associateBy { it.dirs }

            fun fromChar(c: Char): Tile = BY_SYMBOL[c] ?: error("Unknown tile: $c")
            fun fromDirs(dirs: Set<Dir>): Tile = BY_DIRS[dirs] ?: error("No pipe for dirs: $dirs")
        }
    }
}
