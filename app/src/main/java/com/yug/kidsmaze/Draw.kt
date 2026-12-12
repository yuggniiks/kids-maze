package com.yug.kidsmaze

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.sin

/** Shared drawing helpers for the chunky, retro look. */
object Draw {
    val font: Typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x66000000 }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = font
        textAlign = Paint.Align.CENTER
    }
    private val starPath = Path()

    /** A rounded "pixel" button with a drop shadow. */
    fun button(
        canvas: Canvas,
        r: RectF,
        color: Int,
        label: String,
        textColor: Int = 0xFFFFFFFF.toInt(),
        textScale: Float = 0.42f,
    ) {
        val radius = r.height() * 0.22f
        val off = r.height() * 0.07f
        canvas.drawRoundRect(r.left, r.top + off, r.right, r.bottom + off, radius, radius, shadow)
        fill.color = color
        canvas.drawRoundRect(r, radius, radius, fill)
        if (label.isNotEmpty()) {
            text.color = textColor
            text.textSize = r.height() * textScale
            fitText(label, r.width() * 0.9f)
            canvas.drawText(label, r.centerX(), r.centerY() - (text.ascent() + text.descent()) / 2, text)
        }
    }

    fun label(canvas: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, maxWidth: Float = Float.MAX_VALUE) {
        text.color = color
        text.textSize = size
        fitText(s, maxWidth)
        canvas.drawText(s, x, y - (text.ascent() + text.descent()) / 2, text)
    }

    private fun fitText(s: String, maxWidth: Float) {
        val w = text.measureText(s)
        if (w > maxWidth && w > 0f) text.textSize *= maxWidth / w
    }

    fun star(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        starPath.reset()
        for (i in 0 until 10) {
            val a = Math.PI / 2 + i * Math.PI / 5
            val rr = if (i % 2 == 0) radius else radius * 0.45f
            val x = cx + (rr * cos(a)).toFloat()
            val y = cy - (rr * sin(a)).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()
        canvas.drawPath(starPath, paint)
    }

    /** Filled triangle pointing in [d], centred in [r]. */
    fun arrow(canvas: Canvas, r: RectF, d: Dir, paint: Paint) {
        val s = r.width() * 0.28f
        val cx = r.centerX()
        val cy = r.centerY()
        starPath.reset()
        when (d) {
            Dir.N -> { starPath.moveTo(cx, cy - s); starPath.lineTo(cx + s, cy + s * 0.7f); starPath.lineTo(cx - s, cy + s * 0.7f) }
            Dir.S -> { starPath.moveTo(cx, cy + s); starPath.lineTo(cx + s, cy - s * 0.7f); starPath.lineTo(cx - s, cy - s * 0.7f) }
            Dir.W -> { starPath.moveTo(cx - s, cy); starPath.lineTo(cx + s * 0.7f, cy - s); starPath.lineTo(cx + s * 0.7f, cy + s) }
            Dir.E -> { starPath.moveTo(cx + s, cy); starPath.lineTo(cx - s * 0.7f, cy - s); starPath.lineTo(cx - s * 0.7f, cy + s) }
        }
        starPath.close()
        canvas.drawPath(starPath, paint)
    }
}
