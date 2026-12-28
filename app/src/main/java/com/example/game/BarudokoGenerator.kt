package com.example.game

import kotlin.math.abs

/**
 * Deterministic puzzle generator ported bit-for-bit from Barudoko's JS engine.
 * Ensures connected colour regions and a unique Queens-with-regions solution
 * where no two chestnuts share a row, column, region, or touch (even diagonally).
 */
object BarudokoGenerator {

    private val BOARD_SIZES = intArrayOf(8, 9, 10)
    private val DIRS = arrayOf(
        intArrayOf(1, 0),
        intArrayOf(-1, 0),
        intArrayOf(0, 1),
        intArrayOf(0, -1),
    )

    class Mulberry32(seed: Int) {
        private var state: Int = seed

        fun nextDouble(): Double {
            state = state + 0x6D2B79F5
            var t = (state xor (state ushr 15)) * (1 or state)
            t = (t + (t xor (t ushr 7)) * (61 or t)) xor t
            val unsigned = (t xor (t ushr 14)).toUInt()
            return unsigned.toDouble() / 4294967296.0
        }
    }

    /** Matches JS hash2(a, b) using 32-bit wrapping arithmetic and unsigned output. */
    fun hash2(a: Int, b: Int): Int {
        var h = ((a xor 0x9E3779B9u.toInt()) * 0x85EBCA6Bu.toInt()) xor
            ((b + 0x7F4A7C15) * 0xC2B2AE35u.toInt())
        h = h xor (h ushr 15)
        h *= 0x2C1B3C6D
        h = h xor (h ushr 12)
        return h
    }

    private fun shuffle(arr: IntArray, rng: Mulberry32): IntArray {
        for (i in arr.size - 1 downTo 1) {
            val j = (rng.nextDouble() * (i + 1)).toInt()
            val tmp = arr[i]
            arr[i] = arr[j]
            arr[j] = tmp
        }
        return arr
    }

    /** Every run of three levels is a shuffled 8, 9, 10. */
    fun sizeFor(level: Int): Int {
        val safeLevel = level.coerceAtLeast(1)
        val block = (safeLevel - 1) / 3
        val idx = (safeLevel - 1) % 3
        return shuffle(BOARD_SIZES.copyOf(), Mulberry32(hash2(block, 5)))[idx]
    }

    private fun randomQueens(n: Int, rng: Mulberry32): IntArray {
        val cols = IntArray(n)
        val used = BooleanArray(n)

        fun rec(r: Int): Boolean {
            if (r == n) return true
            val order = IntArray(n) { it }
            shuffle(order, rng)
            for (c in order) {
                if (used[c]) continue
                if (r > 0 && abs(c - cols[r - 1]) <= 1) continue
                used[c] = true
                cols[r] = c
                if (rec(r + 1)) return true
                used[c] = false
            }
            return false
        }

        rec(0)
        return cols
    }

    private fun growRegions(n: Int, sol: IntArray, rng: Mulberry32): IntArray {
        val total = n * n
        val reg = IntArray(total) { -1 }
        val candIdx = ArrayList<Int>(total * 2)
        val candId = ArrayList<Int>(total * 2)

        fun addNeighbors(idx: Int, id: Int) {
            val r = idx / n
            val c = idx % n
            for (d in DIRS) {
                val nr = r + d[0]
                val nc = c + d[1]
                if (nr < 0 || nc < 0 || nr >= n || nc >= n) continue
                val ni = nr * n + nc
                if (reg[ni] == -1) {
                    candIdx.add(ni)
                    candId.add(id)
                }
            }
        }

        for (i in 0 until n) {
            reg[i * n + sol[i]] = i
        }
        for (i in 0 until n) {
            addNeighbors(i * n + sol[i], i)
        }

        var left = total - n
        while (left > 0 && candIdx.isNotEmpty()) {
            val k = (rng.nextDouble() * candIdx.size).toInt()
            val last = candIdx.size - 1
            val itemIdx = candIdx[k]
            val itemId = candId[k]
            candIdx[k] = candIdx[last]
            candId[k] = candId[last]
            candIdx.removeAt(last)
            candId.removeAt(last)

            if (reg[itemIdx] != -1) continue
            reg[itemIdx] = itemId
            left--
            addNeighbors(itemIdx, itemId)
        }
        return reg
    }

    /** True when region [id] stays a single orthogonally connected component without [excludedIdx]. */
    fun connectedWithout(n: Int, reg: IntArray, excludedIdx: Int, id: Int): Boolean {
        val totalCells = n * n
        var count = 0
        var start = -1
        for (i in 0 until totalCells) {
            if (reg[i] == id && i != excludedIdx) {
                count++
                if (start < 0) start = i
            }
        }
        if (count == 0) return false

        val seen = BooleanArray(totalCells)
        val stack = IntArray(totalCells)
        var top = 0
        stack[top++] = start
        seen[start] = true
        var reached = 0

        while (top > 0) {
            val cur = stack[--top]
            reached++
            val r = cur / n
            val c = cur % n
            if (r > 0) {
                val nb = cur - n
                if (nb != excludedIdx && reg[nb] == id && !seen[nb]) {
                    seen[nb] = true
                    stack[top++] = nb
                }
            }
            if (r < n - 1) {
                val nb = cur + n
                if (nb != excludedIdx && reg[nb] == id && !seen[nb]) {
                    seen[nb] = true
                    stack[top++] = nb
                }
            }
            if (c > 0) {
                val nb = cur - 1
                if (nb != excludedIdx && reg[nb] == id && !seen[nb]) {
                    seen[nb] = true
                    stack[top++] = nb
                }
            }
            if (c < n - 1) {
                val nb = cur + 1
                if (nb != excludedIdx && reg[nb] == id && !seen[nb]) {
                    seen[nb] = true
                    stack[top++] = nb
                }
            }
        }
        return reached == count
    }

    /** First valid solution differing from [sol], or null if [sol] is unique. */
    fun findOther(n: Int, reg: IntArray, sol: IntArray): IntArray? {
        val usedCol = BooleanArray(n)
        val usedReg = BooleanArray(n)
        val cur = IntArray(n) { -1 }
        var found: IntArray? = null

        fun rec(r: Int, prevC: Int): Boolean {
            if (r == n) {
                for (k in 0 until n) {
                    if (cur[k] != sol[k]) {
                        found = cur.copyOf()
                        return true
                    }
                }
                return false
            }
            for (c in 0 until n) {
                if (usedCol[c] || abs(c - prevC) <= 1) continue
                val g = reg[r * n + c]
                if (usedReg[g]) continue
                usedCol[c] = true
                usedReg[g] = true
                cur[r] = c
                if (rec(r + 1, c)) return true
                usedCol[c] = false
                usedReg[g] = false
            }
            return false
        }

        rec(0, -9)
        return found
    }

    private fun repair(
        n: Int,
        reg: IntArray,
        sol: IntArray,
        rng: Mulberry32,
        maxIter: Int,
    ): Boolean {
        val diffBuf = IntArray(n)
        val optsBuf = IntArray(4)

        for (it in 0 until maxIter) {
            val other = findOther(n, reg, sol) ?: return true
            var diffLen = 0
            for (r in 0 until n) {
                if (other[r] != sol[r]) {
                    diffBuf[diffLen++] = r
                }
            }
            for (i in diffLen - 1 downTo 1) {
                val j = (rng.nextDouble() * (i + 1)).toInt()
                val tmp = diffBuf[i]
                diffBuf[i] = diffBuf[j]
                diffBuf[j] = tmp
            }

            var moved = false
            for (q in 0 until diffLen) {
                val row = diffBuf[q]
                val c = other[row]
                val idx = row * n + c
                val curReg = reg[idx]
                var optLen = 0
                if (row > 0 && reg[idx - n] != curReg) optsBuf[optLen++] = reg[idx - n]
                if (row < n - 1 && reg[idx + n] != curReg) optsBuf[optLen++] = reg[idx + n]
                if (c > 0 && reg[idx - 1] != curReg) optsBuf[optLen++] = reg[idx - 1]
                if (c < n - 1 && reg[idx + 1] != curReg) optsBuf[optLen++] = reg[idx + 1]

                if (optLen == 0 || !connectedWithout(n, reg, idx, curReg)) continue
                reg[idx] = optsBuf[(rng.nextDouble() * optLen).toInt()]
                moved = true
                break
            }
            if (!moved) return false
        }
        return false
    }

    fun makePuzzle(n: Int, seed: Int): BarudokoPuzzle {
        for (attempt in 0 until 400) {
            val rng = Mulberry32(hash2(seed, attempt))
            val sol = randomQueens(n, rng)
            val reg = growRegions(n, sol, rng)
            if (repair(n, reg, sol, rng, 400)) {
                return BarudokoPuzzle(
                    size = n,
                    regions = reg.toList(),
                    solution = sol.toList(),
                    unique = true,
                )
            }
        }
        val fallbackRng = Mulberry32(hash2(seed, 99999))
        val fallbackSol = randomQueens(n, fallbackRng)
        return BarudokoPuzzle(
            size = n,
            regions = growRegions(n, fallbackSol, fallbackRng).toList(),
            solution = fallbackSol.toList(),
            unique = false,
        )
    }

    fun generateForLevel(level: Int): BarudokoPuzzle {
        val n = sizeFor(level)
        return makePuzzle(n, hash2(level, n))
    }
}
