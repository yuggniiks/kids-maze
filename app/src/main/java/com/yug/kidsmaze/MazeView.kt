package com.yug.kidsmaze

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import java.util.EnumMap
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@SuppressLint("ViewConstructor")
class MazeView(
    context: Context,
    private val level: Level,
    private val prefs: Prefs,
    private val sfx: SoundFx,
    private val onMenu: () -> Unit,
) : View(context) {

    private val useArrows = prefs.useArrows

    // ---- game state ----
    private var maze = Maze(level.cols, level.rows)
    private var pc = 0
    private var pr = 0
    private var visited = BooleanArray(level.cols * level.rows)
    private var drawX = 0f
    private var drawY = 0f
    private var won = false
    private var wonAt = 0L
    private var hintPath: List<Int> = emptyList()
    private var hintUntil = 0L
    private var lastFrame = 0L
    private var lastStepSound = 0L

    private val goalC get() = maze.cols - 1
    private val goalR get() = maze.rows - 1

    // ---- layout ----
    private var cell = 0f
    private var mx = 0f
    private var my = 0f
    private val menuBtn = RectF()
    private val newBtn = RectF()
    private val hintBtn = RectF()
    private val soundBtn = RectF()
    private val musicBtn = RectF()
    private val arrowRects = EnumMap<Dir, RectF>(Dir::class.java)
    private val panel = RectF()
    private val nextBtn = RectF()
    private val winMenuBtn = RectF()

    // ---- paints ----
    private val bg = 0xFF1B1F3B.toInt()
    private val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF262B52.toInt() }
    private val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = level.color
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55FFFFFF }
    private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFD23F.toInt() }
    private val goalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFD23F.toInt() }
    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF9F1C.toInt() }
    private val eyeWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val eyeBlack = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF111111.toInt() }
    private val arrowBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val dimPaint = Paint().apply { color = 0x99000000.toInt() }
    private val confettiPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // ---- input ----
    private enum class Gesture { NONE, DRAG, ARROW, BUTTON }

    private var gesture = Gesture.NONE
    private var downX = 0f
    private var downY = 0f
    private var swipeUsed = false
    private val swipeMin = 22f * context.resources.displayMetrics.density
    private var heldDir: Dir? = null
    private var lastDir = Dir.E
    private val repeatHandler = Handler(Looper.getMainLooper())
    private val repeater = object : Runnable {
        override fun run() {
            val d = heldDir ?: return
            tryMove(d, true)
            repeatHandler.postDelayed(this, 170)
        }
    }

    // ---- celebration ----
    private class Particle(
        var x: Float, var y: Float,
        var vx: Float, var vy: Float,
        val color: Int, val size: Float,
    )

    private val confetti = ArrayList<Particle>()
    private val confettiColors = intArrayOf(
        0xFFFF4D6D.toInt(), 0xFFFFD23F.toInt(), 0xFF4CD964.toInt(),
        0xFF3FA9F5.toInt(), 0xFFB06CFF.toInt(), 0xFFFF9F1C.toInt(),
    )

    init {
        visited[0] = true
        sfx.play("start")
    }

    // ------------------------------------------------------------------ layout

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) = layoutAll()

    private fun layoutAll() {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val top = h * 0.11f
        val side = if (useArrows) w * 0.25f else 0f
        val pad = h * 0.035f
        val availW = w - side - pad * 2
        val availH = h - top - pad * 2
        cell = min(availW / maze.cols, availH / maze.rows)
        mx = pad + (availW - cell * maze.cols) / 2
        my = top + pad * 0.6f + (availH - cell * maze.rows) / 2
        wallPaint.strokeWidth = max(4f, cell * 0.13f)

        val bh = top * 0.72f
        val by = (top - bh) / 2 + h * 0.01f
        menuBtn.set(pad, by, pad + bh * 2.8f, by + bh)
        hintBtn.set(w - pad - bh * 2.6f, by, w - pad, by + bh)
        newBtn.set(hintBtn.left - pad * 0.6f - bh * 3.8f, by, hintBtn.left - pad * 0.6f, by + bh)
        musicBtn.set(newBtn.left - pad * 1.2f - bh * 2.8f, by, newBtn.left - pad * 1.2f, by + bh)
        soundBtn.set(musicBtn.left - pad * 0.6f - bh * 2.8f, by, musicBtn.left - pad * 0.6f, by + bh)

        arrowRects.clear()
        if (useArrows) {
            val cx = w - side / 2 - pad * 0.3f
            val cy = top + (h - top) / 2
            val s = min(side * 0.31f, (h - top) * 0.25f)
            val g = s * 1.08f
            arrowRects[Dir.N] = RectF(cx - s / 2, cy - g - s / 2, cx + s / 2, cy - g + s / 2)
            arrowRects[Dir.S] = RectF(cx - s / 2, cy + g - s / 2, cx + s / 2, cy + g + s / 2)
            arrowRects[Dir.W] = RectF(cx - g - s / 2, cy - s / 2, cx - g + s / 2, cy + s / 2)
            arrowRects[Dir.E] = RectF(cx + g - s / 2, cy - s / 2, cx + g + s / 2, cy + s / 2)
        }

        val pw = w * 0.5f
        val ph = h * 0.5f
        panel.set((w - pw) / 2, (h - ph) / 2, (w + pw) / 2, (h + ph) / 2)
        val bw = pw * 0.38f
        val bb = ph * 0.2f
        val byy = panel.bottom - ph * 0.12f - bb
        winMenuBtn.set(panel.centerX() - pw * 0.04f - bw, byy, panel.centerX() - pw * 0.04f, byy + bb)
        nextBtn.set(panel.centerX() + pw * 0.04f, byy, panel.centerX() + pw * 0.04f + bw, byy + bb)
    }

    // ------------------------------------------------------------------ game logic

    private fun newMaze() {
        maze = Maze(level.cols, level.rows)
        pc = 0
        pr = 0
        drawX = 0f
        drawY = 0f
        visited = BooleanArray(maze.cols * maze.rows)
        visited[0] = true
        won = false
        confetti.clear()
        hintUntil = 0L
        layoutAll()
        sfx.play("start")
    }

    private fun tryMove(d: Dir, fromArrow: Boolean): Boolean {
        if (won) return false
        if (!maze.canMove(pc, pr, d)) {
            if (fromArrow) sfx.play("bump")
            return false
        }
        pc += d.dc
        pr += d.dr
        lastDir = d
        visited[maze.index(pc, pr)] = true
        val now = SystemClock.uptimeMillis()
        if (now - lastStepSound > 60) {
            sfx.play("step", 0.7f)
            lastStepSound = now
        }
        if (pc == goalC && pr == goalR) win()
        return true
    }

    private fun win() {
        won = true
        wonAt = SystemClock.uptimeMillis()
        heldDir = null
        repeatHandler.removeCallbacks(repeater)
        prefs.addSolved(level)
        sfx.play("win")
        val w = width.toFloat()
        val h = height.toFloat()
        val scale = h / 1600f
        val rnd = Random(System.nanoTime())
        repeat(160) {
            confetti.add(
                Particle(
                    x = rnd.nextFloat() * w,
                    y = -rnd.nextFloat() * h * 0.5f,
                    vx = (rnd.nextFloat() - 0.5f) * 300f * scale,
                    vy = (200f + rnd.nextFloat() * 400f) * scale,
                    color = confettiColors[rnd.nextInt(confettiColors.size)],
                    size = (10f + rnd.nextFloat() * 14f) * scale * 1.6f,
                )
            )
        }
    }

    private fun showHint() {
        if (won) return
        hintPath = maze.solve(pc, pr, goalC, goalR)
        hintUntil = SystemClock.uptimeMillis() + 3500
        sfx.play("hint")
    }

    // ------------------------------------------------------------------ drawing

    private fun cx(c: Float) = mx + (c + 0.5f) * cell
    private fun cy(r: Float) = my + (r + 0.5f) * cell

    override fun onDraw(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        val dt = if (lastFrame == 0L) 0.016f else ((now - lastFrame) / 1000f).coerceAtMost(0.05f)
        lastFrame = now
        val w = width.toFloat()
        val h = height.toFloat()

        canvas.drawColor(bg)

        // floor
        val edge = wallPaint.strokeWidth
        canvas.drawRoundRect(
            mx - edge, my - edge, mx + cell * maze.cols + edge, my + cell * maze.rows + edge,
            edge * 2, edge * 2, floorPaint,
        )

        // trail of visited cells
        val dot = cell * 0.12f
        for (r in 0 until maze.rows) for (c in 0 until maze.cols) {
            if (visited[maze.index(c, r)]) canvas.drawCircle(cx(c.toFloat()), cy(r.toFloat()), dot, trailPaint)
        }

        // hint path
        if (now < hintUntil && hintPath.isNotEmpty()) {
            val fade = ((hintUntil - now) / 600f).coerceAtMost(1f)
            hintPaint.alpha = (255 * fade).toInt()
            val shown = min(hintPath.size, ((3500 - (hintUntil - now)) / 25L).toInt() + 1)
            for (i in 0 until shown) {
                val idx = hintPath[i]
                canvas.drawCircle(cx((idx % maze.cols).toFloat()), cy((idx / maze.cols).toFloat()), cell * 0.16f, hintPaint)
            }
        }

        // goal
        val pulse = 1f + 0.1f * sin(now / 180.0).toFloat()
        Draw.star(canvas, cx(goalC.toFloat()), cy(goalR.toFloat()), cell * 0.4f * pulse, goalPaint)

        // walls (each cell draws its north and west sides; the outer east/south edges close the box)
        for (r in 0 until maze.rows) for (c in 0 until maze.cols) {
            val x0 = mx + c * cell
            val y0 = my + r * cell
            if (maze.hasWall(c, r, Dir.N)) canvas.drawLine(x0, y0, x0 + cell, y0, wallPaint)
            if (maze.hasWall(c, r, Dir.W)) canvas.drawLine(x0, y0, x0, y0 + cell, wallPaint)
            if (c == maze.cols - 1 && maze.hasWall(c, r, Dir.E)) canvas.drawLine(x0 + cell, y0, x0 + cell, y0 + cell, wallPaint)
            if (r == maze.rows - 1 && maze.hasWall(c, r, Dir.S)) canvas.drawLine(x0, y0 + cell, x0 + cell, y0 + cell, wallPaint)
        }

        // player glides toward its cell
        val k = 1f - exp(-dt * 20f)
        drawX += (pc - drawX) * k
        drawY += (pr - drawY) * k
        if (abs(pc - drawX) < 0.002f) drawX = pc.toFloat()
        if (abs(pr - drawY) < 0.002f) drawY = pr.toFloat()
        drawPlayer(canvas, cx(drawX), cy(drawY), now)

        // top bar
        Draw.button(canvas, menuBtn, 0xFF3A3F6B.toInt(), "< Menu")
        Draw.button(canvas, newBtn, level.color, "New Maze")
        Draw.button(canvas, hintBtn, 0xFFFFD23F.toInt(), "Hint", 0xFF1B1F3B.toInt())
        val on = 0xFF2ECC71.toInt()
        val off = 0xFF3A3F6B.toInt()
        Draw.button(canvas, soundBtn, if (prefs.sound) on else off, if (prefs.sound) "Sound ON" else "Sound OFF")
        Draw.button(canvas, musicBtn, if (prefs.music) on else off, if (prefs.music) "Music ON" else "Music OFF")
        val titleX = (menuBtn.right + soundBtn.left) / 2
        Draw.label(
            canvas, "${level.ordinal + 1}. ${level.title}", titleX, menuBtn.centerY(),
            menuBtn.height() * 0.6f, 0xFFFFFFFF.toInt(), soundBtn.left - menuBtn.right - h * 0.04f,
        )

        // arrow pad
        for ((d, r) in arrowRects) {
            val held = heldDir == d
            Draw.button(canvas, r, if (held) level.color else 0xFF3A3F6B.toInt(), "")
            arrowBg.color = if (held) 0xFF1B1F3B.toInt() else 0xFFFFFFFF.toInt()
            Draw.arrow(canvas, r, d, arrowBg)
        }

        if (won) drawWin(canvas, now, dt, w, h)

        postInvalidateOnAnimation()
    }

    private fun drawPlayer(canvas: Canvas, x: Float, y: Float, now: Long) {
        val bob = if (won) sin(now / 90.0).toFloat() * cell * 0.06f else 0f
        val r = cell * 0.34f
        canvas.drawCircle(x, y + bob, r, playerPaint)
        // eyes look in the last direction moved
        val lookX = lastDir.dc * r * 0.12f
        val lookY = lastDir.dr * r * 0.12f
        val ex = r * 0.36f
        val ey = -r * 0.18f
        val er = r * 0.26f
        for (s in intArrayOf(-1, 1)) {
            canvas.drawCircle(x + s * ex, y + ey + bob, er, eyeWhite)
            canvas.drawCircle(x + s * ex + lookX, y + ey + lookY + bob, er * 0.5f, eyeBlack)
        }
    }

    private fun drawWin(canvas: Canvas, now: Long, dt: Float, w: Float, h: Float) {
        val sinceWin = now - wonAt
        if (sinceWin > 700) {
            canvas.drawRect(0f, 0f, w, h, dimPaint)
            Draw.button(canvas, panel, 0xFF262B52.toInt(), "")
            Draw.label(canvas, "YOU DID IT!", panel.centerX(), panel.top + panel.height() * 0.25f, panel.height() * 0.17f, 0xFFFFD23F.toInt(), panel.width() * 0.9f)
            val starR = panel.height() * 0.07f
            for (i in -1..1) {
                Draw.star(canvas, panel.centerX() + i * starR * 2.6f, panel.top + panel.height() * 0.48f, starR, goalPaint)
            }
            Draw.button(canvas, winMenuBtn, 0xFF3A3F6B.toInt(), "Menu")
            Draw.button(canvas, nextBtn, 0xFF2ECC71.toInt(), "Next Maze")
        }
        val gravity = h * 0.4f
        val it = confetti.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.vy += gravity * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            if (p.y > h + p.size) { it.remove(); continue }
            confettiPaint.color = p.color
            canvas.drawRect(p.x, p.y, p.x + p.size, p.y + p.size * 0.6f, confettiPaint)
        }
    }

    // ------------------------------------------------------------------ input

    private fun arrowAt(x: Float, y: Float): Dir? {
        for ((d, r) in arrowRects) {
            val slack = r.width() * 0.08f
            if (x >= r.left - slack && x <= r.right + slack && y >= r.top - slack && y <= r.bottom + slack) return d
        }
        return null
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val x = e.x
        val y = e.y
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                gesture = Gesture.BUTTON
                if (won) {
                    if (SystemClock.uptimeMillis() - wonAt > 900) {
                        if (nextBtn.contains(x, y)) { sfx.play("click"); newMaze() }
                        else if (winMenuBtn.contains(x, y)) { sfx.play("click"); onMenu() }
                    }
                    return true
                }
                when {
                    menuBtn.contains(x, y) -> { sfx.play("click"); onMenu() }
                    newBtn.contains(x, y) -> { sfx.play("click"); newMaze() }
                    hintBtn.contains(x, y) -> showHint()
                    soundBtn.contains(x, y) -> {
                        prefs.sound = !prefs.sound
                        sfx.enabled = prefs.sound
                        sfx.play("click")
                    }
                    musicBtn.contains(x, y) -> {
                        prefs.music = !prefs.music
                        sfx.musicEnabled = prefs.music
                        sfx.play("click")
                    }
                    else -> {
                        val d = arrowAt(x, y)
                        if (d != null) {
                            gesture = Gesture.ARROW
                            heldDir = d
                            tryMove(d, true)
                            repeatHandler.postDelayed(repeater, 320)
                        } else if (!useArrows) {
                            gesture = Gesture.DRAG
                            downX = x
                            downY = y
                            swipeUsed = false
                        } else {
                            gesture = Gesture.NONE
                        }
                    }
                }
            }
            // One swipe = one step, in the swipe's main direction.
            MotionEvent.ACTION_MOVE -> if (gesture == Gesture.DRAG && !swipeUsed) {
                val dx = x - downX
                val dy = y - downY
                if (max(abs(dx), abs(dy)) >= swipeMin) {
                    swipeUsed = true
                    val d = if (abs(dx) >= abs(dy)) {
                        if (dx > 0) Dir.E else Dir.W
                    } else {
                        if (dy > 0) Dir.S else Dir.N
                    }
                    tryMove(d, true)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                // Catch very fast flicks that lifted before a move event crossed the threshold.
                if (e.actionMasked == MotionEvent.ACTION_UP && gesture == Gesture.DRAG && !swipeUsed) {
                    val dx = x - downX
                    val dy = y - downY
                    if (max(abs(dx), abs(dy)) >= swipeMin) {
                        swipeUsed = true
                        tryMove(if (abs(dx) >= abs(dy)) (if (dx > 0) Dir.E else Dir.W) else (if (dy > 0) Dir.S else Dir.N), true)
                    }
                }
                gesture = Gesture.NONE
                heldDir = null
                repeatHandler.removeCallbacks(repeater)
            }
        }
        return true
    }

    override fun onDetachedFromWindow() {
        repeatHandler.removeCallbacks(repeater)
        super.onDetachedFromWindow()
    }
}
