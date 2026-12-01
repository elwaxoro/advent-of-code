package org.elwaxoro.advent.y2017

import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 25: The Halting Problem
 */
class Dec25 : PuzzleDayTester(25, 2017) {

    /**
     * arg this one is actually just writing the parser
     */
    override fun part1(): Any = loader().let { (startState, diagnostic, states) ->
        val tape = mutableSetOf<Int>()
        var cursor = 0
        var state = startState
        repeat(diagnostic) {
            val action = states.getValue(state).getValue(cursor in tape)
            if (action.write) tape.add(cursor) else tape.remove(cursor)
            cursor += if (action.moveRight) 1 else -1
            state = action.nextState
        }
        tape.size
    }

    override fun part2(): Any = "Merry Christmas!"

    private data class Action(val write: Boolean, val moveRight: Boolean, val nextState: String)

    private data class Blueprint(
        val startState: String,
        val diagnostic: Int,
        val states: Map<String, Map<Boolean, Action>>
    )

    private fun loader() = load(delimiter = "\n\n").map { it.trim() }.filter { it.isNotEmpty() }.let { blocks ->
        val (s, d) = blocks.first().split("\n")
        val startState = s.replace("Begin in state ", "").replace(".", "").trim()
        val diagnostic = d.replace("Perform a diagnostic checksum after ", "").replace(" steps.", "").trim().toInt()

        val states = blocks.drop(1).associate { block ->
            val lines = block.split("\n")
            val name = lines[0].replace("In state ", "").replace(":", "").trim()
            val actions = lines.drop(1).chunked(4).associate { loadAction(it) }
            name to actions
        }
        Blueprint(startState, diagnostic, states)
    }

    private fun loadAction(lines: List<String>): Pair<Boolean, Action> {
        val compare = lines[0].contains("1")
        val write = lines[1].replace("- Write the value ", "").replace(".", "").trim().toInt() == 1
        val moveRight = lines[2].contains("right")
        val nextState = lines[3].replace("- Continue with state ", "").replace(".", "").trim()
        return compare to Action(write, moveRight, nextState)
    }
}
