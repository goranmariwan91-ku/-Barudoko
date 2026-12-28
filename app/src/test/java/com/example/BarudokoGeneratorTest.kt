package com.example

import com.example.game.BarudokoGenerator
import com.example.game.formatElapsedTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class BarudokoGeneratorTest {

    @Test
    fun `sizeFor mixes 8, 9, and 10 every block of three levels`() {
        for (blockStart in listOf(1, 4, 7, 10)) {
            val sizes = setOf(
                BarudokoGenerator.sizeFor(blockStart),
                BarudokoGenerator.sizeFor(blockStart + 1),
                BarudokoGenerator.sizeFor(blockStart + 2),
            )
            assertEquals(setOf(8, 9, 10), sizes)
        }
    }

    @Test
    fun `generated puzzles for levels 1 to 6 are valid and unique`() {
        for (level in 1..6) {
            val puzzle = BarudokoGenerator.generateForLevel(level)
            val n = puzzle.size
            assertEquals(n * n, puzzle.regions.size)
            assertEquals(n, puzzle.solution.size)

            // Every region ID 0..n-1 present and each queen sits in distinct column & region, no touching
            val usedCols = mutableSetOf<Int>()
            val usedRegs = mutableSetOf<Int>()
            for (r in 0 until n) {
                val c = puzzle.solution[r]
                assertTrue("col out of bounds", c in 0 until n)
                assertTrue("duplicate col", usedCols.add(c))
                val regId = puzzle.regions[r * n + c]
                assertTrue("reg out of bounds", regId in 0 until n)
                assertTrue("duplicate reg", usedRegs.add(regId))
                if (r > 0) {
                    assertTrue("queens touch", abs(c - puzzle.solution[r - 1]) > 1)
                }
            }

            if (puzzle.unique) {
                val other = BarudokoGenerator.findOther(
                    n,
                    puzzle.regions.toIntArray(),
                    puzzle.solution.toIntArray(),
                )
                assertNull("Expected unique solution for level $level", other)
            }
        }
    }

    @Test
    fun `formatElapsedTime formats mm ss cleanly`() {
        assertEquals("00:00", formatElapsedTime(0L))
        assertEquals("00:09", formatElapsedTime(9_900L))
        assertEquals("01:05", formatElapsedTime(65_000L))
        assertEquals("12:34", formatElapsedTime(754_500L))
    }
}
