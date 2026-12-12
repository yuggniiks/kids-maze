package com.yug.kidsmaze

import kotlin.random.Random

enum class Dir(val bit: Int, val dc: Int, val dr: Int) {
    N(1, 0, -1), E(2, 1, 0), S(4, 0, 1), W(8, -1, 0);

    val opposite: Dir
        get() = when (this) {
            N -> S
            S -> N
            E -> W
            W -> E
        }
}

/**
 * A "perfect" maze: every cell is reachable and there is exactly one route
 * between any two cells, so the goal is always solvable.
 * Built with a randomised depth-first search (recursive backtracker).
 */
class Maze(val cols: Int, val rows: Int, seed: Long = System.nanoTime()) {

    /** Wall bitmask per cell, using [Dir.bit]. All walls start closed. */
    private val walls = IntArray(cols * rows) { 15 }

    init {
        generate(Random(seed))
    }

    fun index(c: Int, r: Int) = r * cols + c

    fun inBounds(c: Int, r: Int) = c in 0 until cols && r in 0 until rows

    fun hasWall(c: Int, r: Int, d: Dir) = walls[index(c, r)] and d.bit != 0

    fun canMove(c: Int, r: Int, d: Dir): Boolean =
        inBounds(c + d.dc, r + d.dr) && !hasWall(c, r, d)

    private fun generate(rnd: Random) {
        val seen = BooleanArray(cols * rows)
        val stack = ArrayDeque<Int>()
        val start = 0
        seen[start] = true
        stack.addLast(start)
        val options = ArrayList<Dir>(4)
        while (stack.isNotEmpty()) {
            val cur = stack.last()
            val c = cur % cols
            val r = cur / cols
            options.clear()
            for (d in Dir.values()) {
                val nc = c + d.dc
                val nr = r + d.dr
                if (inBounds(nc, nr) && !seen[index(nc, nr)]) options.add(d)
            }
            if (options.isEmpty()) {
                stack.removeLast()
                continue
            }
            val d = options[rnd.nextInt(options.size)]
            val nc = c + d.dc
            val nr = r + d.dr
            val next = index(nc, nr)
            walls[cur] = walls[cur] and d.bit.inv()
            walls[next] = walls[next] and d.opposite.bit.inv()
            seen[next] = true
            stack.addLast(next)
        }
    }

    /** Shortest route as a list of cell indices, from (fc,fr) to (tc,tr) inclusive. */
    fun solve(fc: Int, fr: Int, tc: Int, tr: Int): List<Int> {
        val prev = IntArray(cols * rows) { -1 }
        val start = index(fc, fr)
        val target = index(tc, tr)
        prev[start] = start
        val queue = ArrayDeque<Int>()
        queue.addLast(start)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            if (cur == target) break
            val c = cur % cols
            val r = cur / cols
            for (d in Dir.values()) {
                if (!canMove(c, r, d)) continue
                val n = index(c + d.dc, r + d.dr)
                if (prev[n] == -1) {
                    prev[n] = cur
                    queue.addLast(n)
                }
            }
        }
        if (prev[target] == -1) return emptyList()
        val path = ArrayList<Int>()
        var cur = target
        while (cur != start) {
            path.add(cur)
            cur = prev[cur]
        }
        path.add(start)
        path.reverse()
        return path
    }
}
