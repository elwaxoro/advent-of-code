package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 4: Perilous Pier
 */
class Dec04 : PuzzleDayTester(4, 2026) {

    /**
     * Idea: run a rolling scan window of increasing size over the barcode
     * swap ?s for actual chars as they hit.
     * keep expanding scanner size until there's a pass (max pass size is just barcode length)
     */
    override fun part1(): Any = load().sumOf(::scoreBarcode)

    /**
     * Same as part1, just make one huge barcode
     */
    override fun part2(): Any = scoreBarcode(load().joinToString(""))

    private fun scoreBarcode(barcode: String) =
        (1..barcode.length).first { scanLen ->
            barcode.testScan(scanLen)
        }

    /**
     * Second version trying to use more kotlin helpers
     * is this actually better? idk
     */
    private fun String.testScan(scanLen: Int): Boolean = MutableList(scanLen) { '?' }.let { scanner ->
        chunked(scanLen).all { chunk ->
            chunk.withIndex().all { (idx, char) ->
                when {
                    char == '?' || char == scanner[idx] -> true
                    scanner[idx] == '?' -> true.also { scanner[idx] = char }
                    else -> false
                }
            }
        }
    }

    /**
     * First working scanner
     */
    private fun String.testScanner(scanLen: Int): Boolean {
        val scanner = MutableList(scanLen) { '?' }
        val chunks = chunked(scanLen)
        chunks.forEach { chunk ->
            chunk.indices.forEach { i ->
                if (scanner[i] != chunk[i] && chunk[i] != '?') {
                    if (scanner[i] == '?') {
                        scanner[i] = chunk[i]
                    } else {
                        return false
                    }
                }
            }
        }
        return true
    }
}
