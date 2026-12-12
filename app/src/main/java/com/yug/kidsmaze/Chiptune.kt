package com.yug.kidsmaze

import kotlin.math.abs
import kotlin.math.pow

/**
 * An original, cheerful 8-bit loop: square-wave lead, triangle bass and a soft
 * noise hi-hat, rendered to 16-bit mono PCM. 8 bars in C major at 140 BPM.
 */
object Chiptune {

    private const val BPM = 140f

    // (note, length in eighth notes). "-" is a rest.
    private val lead = listOf(
        // bar 1 (C)
        "E5" to 1, "G5" to 1, "C6" to 2, "G5" to 1, "E5" to 1, "G5" to 2,
        // bar 2 (Am)
        "A5" to 1, "C6" to 1, "E6" to 2, "D6" to 1, "C6" to 1, "A5" to 2,
        // bar 3 (F)
        "F5" to 1, "A5" to 1, "C6" to 2, "A5" to 1, "F5" to 1, "A5" to 1, "C6" to 1,
        // bar 4 (G)
        "B5" to 2, "A5" to 1, "G5" to 1, "D5" to 2, "G5" to 2,
        // bar 5 (C)
        "E5" to 1, "G5" to 1, "C6" to 2, "E6" to 1, "D6" to 1, "C6" to 2,
        // bar 6 (Am)
        "A5" to 1, "C6" to 1, "E6" to 2, "G6" to 2, "E6" to 2,
        // bar 7 (F G)
        "F6" to 2, "E6" to 1, "D6" to 1, "G5" to 1, "A5" to 1, "B5" to 2,
        // bar 8 (C)
        "C6" to 4, "G5" to 2, "-" to 2,
    )

    // quarter notes
    private val bass = listOf(
        "C3", "G3", "C3", "G3",
        "A2", "E3", "A2", "E3",
        "F2", "C3", "F2", "C3",
        "G2", "D3", "G2", "D3",
        "C3", "G3", "C3", "G3",
        "A2", "E3", "A2", "E3",
        "F2", "C3", "G2", "D3",
        "C3", "G3", "C3", "-",
    )

    private fun freq(name: String): Float {
        if (name == "-") return 0f
        val semis = mapOf('C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11)
        val n = semis.getValue(name[0])
        val octave = name.substring(1).toInt()
        val midi = 12 * (octave + 1) + n
        return (440.0 * 2.0.pow((midi - 69) / 12.0)).toFloat()
    }

    fun render(sampleRate: Int): ShortArray {
        val eighth = (60f / BPM / 2f * sampleRate).toInt()
        val total = eighth * 64
        val mix = FloatArray(total)

        // lead: 25% duty square
        var pos = 0
        for ((note, len) in lead) {
            voice(mix, pos, eighth * len, freq(note), sampleRate, 0.16f) { ph -> if (ph < 0.25f) 1f else -1f }
            pos += eighth * len
        }
        // bass: triangle
        pos = 0
        for (note in bass) {
            voice(mix, pos, eighth * 2, freq(note), sampleRate, 0.30f) { ph -> 4f * abs(ph - 0.5f) - 1f }
            pos += eighth * 2
        }
        // hi-hat on every off-beat eighth
        var lfsr = 0x4A5B
        val hatLen = (0.03f * sampleRate).toInt()
        for (i in 0 until 64) {
            if (i % 2 == 0) continue
            val start = i * eighth
            for (j in 0 until hatLen) {
                val bit = (lfsr xor (lfsr shr 1)) and 1
                lfsr = (lfsr shr 1) or (bit shl 14)
                val v = if (lfsr and 1 == 1) 1f else -1f
                mix[start + j] += v * 0.05f * (1f - j.toFloat() / hatLen)
            }
        }

        return ShortArray(total) { i ->
            (mix[i].coerceIn(-1f, 1f) * 0.8f * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private inline fun voice(
        out: FloatArray, start: Int, len: Int, f: Float, sampleRate: Int, amp: Float,
        wave: (Float) -> Float,
    ) {
        if (f <= 0f) return
        val attack = (0.005f * sampleRate).toInt()
        val release = (len * 0.18f).toInt().coerceAtLeast(1)
        var phase = 0f
        val step = f / sampleRate
        for (i in 0 until len) {
            val idx = start + i
            if (idx >= out.size) break
            phase += step
            if (phase >= 1f) phase -= 1f
            val env = when {
                i < attack -> i.toFloat() / attack
                i > len - release -> (len - i).toFloat() / release
                else -> 1f
            }
            out[idx] += wave(phase) * amp * env
        }
    }
}
