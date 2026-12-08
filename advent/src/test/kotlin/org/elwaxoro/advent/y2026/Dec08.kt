package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 8: Word Pass
 */
class Dec08 : PuzzleDayTester(8, 2026) {

    /**
     * start with idx = 1, find idx letters that start from the idx(th) letter, reverse and append to end of string
     */
    override fun part1(): Any = loader().let { params ->
        var password = params.seed
        var idx = 1
        while (password.length < (params.start + params.length)) {
            val reverse = password.substring(idx - 1, idx - 1 + idx).reversed()
            password += reverse
            idx++
        }
        password.substring(params.start - 1, params.start - 1 + params.length)
    }

    /**
     * Same as part 1, but need to add 100_000_000_000_000 to Parameters.start
     * Observation: the middle isn't super important, the front isn't read once the string is long enough
     * Every step k adds k letters to the string
     * 
     * Observation: the entire string can't matter since its too large to store, 
     * need to run backwards and find where each char in the password came from in the seed
     */
    override fun part2(): Any = loader().let { params ->
        val targetStart = params.start.toLong() + 100_000_000_000_000L
        (0 until params.length).map { offset ->
            charAt(params.seed, targetStart - 1L + offset)
        }.joinToString("")
    }

    /**
     * The length of the string after every expansion step "k"
     * is defined by the triangle formula (k * (k+1))/2
     * this is the same just with the starting seed tacked onto the front
     */
    fun triangle(k: Long, seed: String): Long = seed.length + k * (k + 1L) / 2L

    /**
     * Binary search to find where the targetIdx came from within the starting seed
     * Building the string from the bottom up:
     * step k = 1 appends 1 char, k = 2 appends 2... so a long enough string to hold targetIdx would be seed + (1 + 2 + 3 + ... + k)
     * that makes it basically a number triangle with a seed tacked on: seed + (k * (k + 1)) / 2
     */
    private fun charAt(seed: String, targetIdx: Long): Char {
        var idx = targetIdx

        // stop once we've reduced idx to fit within the seed
        while (idx >= seed.length) {
            var low = 1L // lowest possible k
            var high = 200_000_000L // arbitrarily high k that would for sure give us a long enough output string for the puzzle
            while (low < high) {
                val mid = (low + high) / 2L
                if (triangle(mid, seed) > idx) {
                    high = mid
                } else {
                    low = mid + 1L
                }
            }
            val k = low
            val prevLen = triangle(k - 1, seed)
            val d = idx - prevLen
            idx = (2L * k - 2L) - d
        }

        return seed[idx.toInt()]
    }

    private fun loader() = load().take(3).let { (seed, start, length) ->
        Parameters(
            seed.replace("Seed: ", ""),
            start.replace("Password start: ", "").trim().toInt(),
            length.replace("Password length: ", "").trim().toInt(),
        )
    }

    private data class Parameters(
        val seed: String,
        val start: Int, // actual password starts at this idx
        val length: Int // actual password is the last length chars
    )
}
