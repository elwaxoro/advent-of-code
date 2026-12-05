package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 5: Rhythmic Factory
 */
class Dec05 : PuzzleDayTester(5, 2026) {

    /**
     * BRUTE FORCE LETS GOOOOOOO
     */
    override fun part1(): Any = loader().let { buttons ->
        buttons.flatMap { btn1 ->
            buttons.flatMap { btn2 ->
                buttons.map { btn3 ->
                    listOf(btn1, btn2, btn3).click()
                }
            }
        }.distinct().sumOf(String::toInt)
    }

    /**
     * This looks like a job for BFS
     */
    override fun part2(): Any = loader().let { buttons ->
        val seen = mutableSetOf("0")
        val stack = mutableListOf("0")
        while (stack.isNotEmpty()) {
            val input = stack.removeFirst()
            buttons.map { it.click(input) }.filter {
                !seen.contains(it) && it.length < 5
            }.also {
                stack.addAll(it)
                seen.addAll(it)
            }
        }
        seen.sumOf(String::toLong)
    }

    private fun List<Button>.click(): String = fold("0") { acc, button -> button.click(acc) }

    private fun loader() = load(delimiter = " ").map { it.trim('[', ']') }.map { btn ->
        when {
            btn == "oct" -> Button { it.toInt().toString(8) }
            btn == "bksp" -> Button { it.dropLast(1).ifEmpty { "0" } }
            btn.startsWith("/") -> btn[1].digitToInt().let { n -> Button { "${it.toInt() / n}" } }
            btn.startsWith("*") -> btn[1].digitToInt().let { n -> Button { "${it.toInt() * n}" } }
            btn.contains("->") -> Button { it.replace(btn[0], btn[3]) }
            else -> Button { if (it == "0") btn else it + btn }
        }
    }

    private fun interface Button { fun click(input: String): String }
}
