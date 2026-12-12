package com.yug.kidsmaze

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlin.math.min
import kotlin.math.sin

@SuppressLint("ViewConstructor")
class MenuView(
    context: Context,
    private val prefs: Prefs,
    private val sfx: SoundFx,
    private val onPlay: (Level) -> Unit,
) : View(context) {

    private val bg = 0xFF1B1F3B.toInt()
    private val gridPaint = Paint().apply { color = 0x14FFFFFF; strokeWidth = 2f }
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFD23F.toInt() }
    private val levels = Level.values()
    private val cards = Array(levels.size) { RectF() }
    private val dragBtn = RectF()
    private val arrowBtn = RectF()
    private val soundBtn = RectF()
    private val musicBtn = RectF()
    private var pressed = -1

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val W = w.toFloat()
        val H = h.toFloat()
        val margin = W * 0.035f
        val gap = W * 0.02f
        val cardW = (W - 2 * margin - gap * (levels.size - 1)) / levels.size
        val top = H * 0.27f
        val cardH = min(H * 0.42f, cardW * 1.35f)
        for (i in levels.indices) {
            val x = margin + i * (cardW + gap)
            cards[i].set(x, top, x + cardW, top + cardH)
        }
        val by = H * 0.80f
        val bh = H * 0.1f
        val bw = W * 0.2f
        dragBtn.set(W * 0.16f, by, W * 0.16f + bw, by + bh)
        arrowBtn.set(dragBtn.right + gap, by, dragBtn.right + gap + bw, by + bh)
        musicBtn.set(W - margin - bw * 0.8f, by, W - margin, by + bh)
        soundBtn.set(musicBtn.left - gap - bw * 0.8f, by, musicBtn.left - gap, by + bh)
    }

    override fun onDraw(canvas: Canvas) {
        val W = width.toFloat()
        val H = height.toFloat()
        val t = SystemClock.uptimeMillis()
        canvas.drawColor(bg)
        val step = H / 16f
        var x = 0f
        while (x < W) { canvas.drawLine(x, 0f, x, H, gridPaint); x += step }
        var y = 0f
        while (y < H) { canvas.drawLine(0f, y, W, y, gridPaint); y += step }

        // Title with a gentle bounce
        val bounce = sin(t / 300.0).toFloat() * H * 0.008f
        Draw.label(canvas, "MAZE QUEST", W / 2 + H * 0.006f, H * 0.13f + bounce + H * 0.006f, H * 0.13f, 0xFF000000.toInt())
        Draw.label(canvas, "MAZE QUEST", W / 2, H * 0.13f + bounce, H * 0.13f, 0xFFFFD23F.toInt())
        Draw.label(canvas, "Pick a level!", W / 2, H * 0.22f, H * 0.04f, 0xFFFFFFFF.toInt())

        for (i in levels.indices) {
            val lv = levels[i]
            val r = cards[i]
            val lift = if (pressed == i) r.height() * 0.03f else 0f
            val rr = RectF(r.left, r.top + lift, r.right, r.bottom + lift)
            Draw.button(canvas, rr, lv.color, "")
            val cx = rr.centerX()
            Draw.label(canvas, "${i + 1}", cx, rr.top + rr.height() * 0.24f, rr.height() * 0.3f, 0xFFFFFFFF.toInt())
            Draw.label(canvas, lv.title, cx, rr.top + rr.height() * 0.5f, rr.height() * 0.12f, 0xFFFFFFFF.toInt(), rr.width() * 0.9f)
            Draw.label(canvas, lv.ages, cx, rr.top + rr.height() * 0.64f, rr.height() * 0.075f, 0xDDFFFFFF.toInt(), rr.width() * 0.9f)
            Draw.label(canvas, "${lv.cols} x ${lv.rows}", cx, rr.top + rr.height() * 0.75f, rr.height() * 0.065f, 0xBBFFFFFF.toInt(), rr.width() * 0.9f)
            val solved = prefs.solved(lv)
            Draw.star(canvas, cx - rr.width() * 0.16f, rr.top + rr.height() * 0.88f, rr.height() * 0.05f, starPaint)
            Draw.label(canvas, "$solved", cx + rr.width() * 0.08f, rr.top + rr.height() * 0.88f, rr.height() * 0.07f, 0xFFFFFFFF.toInt())
        }

        Draw.label(canvas, "Move with:", dragBtn.left - W * 0.075f, dragBtn.centerY(), H * 0.035f, 0xFFFFFFFF.toInt())
        val on = 0xFF2ECC71.toInt()
        val off = 0xFF3A3F6B.toInt()
        Draw.button(canvas, dragBtn, if (!prefs.useArrows) on else off, "Swipe")
        Draw.button(canvas, arrowBtn, if (prefs.useArrows) on else off, "Arrow buttons")
        Draw.button(canvas, soundBtn, if (prefs.sound) on else off, if (prefs.sound) "Sound ON" else "Sound OFF")
        Draw.button(canvas, musicBtn, if (prefs.music) on else off, if (prefs.music) "Music ON" else "Music OFF")

        postInvalidateOnAnimation()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val x = e.x
        val y = e.y
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                pressed = cards.indexOfFirst { it.contains(x, y) }
                when {
                    dragBtn.contains(x, y) -> { prefs.useArrows = false; sfx.play("click") }
                    arrowBtn.contains(x, y) -> { prefs.useArrows = true; sfx.play("click") }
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
                }
            }
            MotionEvent.ACTION_UP -> {
                val i = pressed
                pressed = -1
                if (i >= 0 && cards[i].contains(x, y)) {
                    onPlay(levels[i])
                }
            }
            MotionEvent.ACTION_CANCEL -> pressed = -1
        }
        return true
    }
}
