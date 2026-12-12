package com.yug.kidsmaze

import kotlin.math.abs
import kotlin.math.pow

/**
 * 8-bit background music: square-wave lead, triangle bass and a soft noise hi-hat,
 * rendered to 16-bit mono PCM. Note lengths are in eighth notes; "-" is a rest.
 */
object Chiptune {

    class Song(
        val name: String,
        val bpm: Float,
        val lead: List<Pair<String, Int>>,
        val bass: List<Pair<String, Int>>,
        val leadDuty: Float = 0.25f,
    )

    /** Original tune written for this game. */
    private val sunny = Song(
        "Sunny Maze", 140f,
        lead = listOf(
            "E5" to 1, "G5" to 1, "C6" to 2, "G5" to 1, "E5" to 1, "G5" to 2,
            "A5" to 1, "C6" to 1, "E6" to 2, "D6" to 1, "C6" to 1, "A5" to 2,
            "F5" to 1, "A5" to 1, "C6" to 2, "A5" to 1, "F5" to 1, "A5" to 1, "C6" to 1,
            "B5" to 2, "A5" to 1, "G5" to 1, "D5" to 2, "G5" to 2,
            "E5" to 1, "G5" to 1, "C6" to 2, "E6" to 1, "D6" to 1, "C6" to 2,
            "A5" to 1, "C6" to 1, "E6" to 2, "G6" to 2, "E6" to 2,
            "F6" to 2, "E6" to 1, "D6" to 1, "G5" to 1, "A5" to 1, "B5" to 2,
            "C6" to 4, "G5" to 2, "-" to 2,
        ),
        bass = q(
            "C3", "G3", "C3", "G3", "A2", "E3", "A2", "E3",
            "F2", "C3", "F2", "C3", "G2", "D3", "G2", "D3",
            "C3", "G3", "C3", "G3", "A2", "E3", "A2", "E3",
            "F2", "C3", "G2", "D3", "C3", "G3", "C3", "-",
        ),
    )

    /** "Korobeiniki", a 19th-century Russian folk song (public domain), our own arrangement. */
    private val korobeiniki = Song(
        "Korobeiniki", 150f,
        lead = listOf(
            "E5" to 2, "B4" to 1, "C5" to 1, "D5" to 2, "C5" to 1, "B4" to 1,
            "A4" to 2, "A4" to 1, "C5" to 1, "E5" to 2, "D5" to 1, "C5" to 1,
            "B4" to 3, "C5" to 1, "D5" to 2, "E5" to 2,
            "C5" to 2, "A4" to 2, "A4" to 4,
            "D5" to 3, "F5" to 1, "A5" to 2, "G5" to 1, "F5" to 1,
            "E5" to 3, "C5" to 1, "E5" to 2, "D5" to 1, "C5" to 1,
            "B4" to 2, "B4" to 1, "C5" to 1, "D5" to 2, "E5" to 2,
            "C5" to 2, "A4" to 2, "A4" to 2, "-" to 2,
        ),
        bass = q(
            "A2", "E3", "A2", "E3", "A2", "E3", "A2", "E3",
            "E2", "B2", "E2", "B2", "A2", "E3", "A2", "E3",
            "D3", "A2", "D3", "A2", "C3", "G2", "C3", "G2",
            "E2", "B2", "E2", "B2", "A2", "E3", "A2", "-",
        ),
        leadDuty = 0.5f,
    )

    /** Minuet in G major, BWV Anh. 114 (Petzold, public domain). 3/4 time. */
    private val minuet = Song(
        "Minuet in G", 130f,
        lead = listOf(
            "D5" to 2, "G4" to 1, "A4" to 1, "B4" to 1, "C5" to 1,
            "D5" to 2, "G4" to 2, "G4" to 2,
            "E5" to 2, "C5" to 1, "D5" to 1, "E5" to 1, "F#5" to 1,
            "G5" to 2, "G4" to 2, "G4" to 2,
            "C5" to 2, "D5" to 1, "C5" to 1, "B4" to 1, "A4" to 1,
            "B4" to 2, "C5" to 1, "B4" to 1, "A4" to 1, "G4" to 1,
            "F#4" to 2, "G4" to 1, "A4" to 1, "B4" to 1, "G4" to 1,
            "A4" to 6,
        ),
        bass = listOf(
            "G3" to 4, "D3" to 2, "B2" to 6,
            "C3" to 6, "B2" to 6,
            "A2" to 6, "G2" to 6,
            "D3" to 4, "B2" to 2, "D3" to 6,
        ),
    )

    val songs = listOf(sunny, korobeiniki, minuet)

    private fun q(vararg notes: String) = notes.map { it to 2 }

    private val semis = mapOf('C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11)

    private fun freq(name: String): Float {
        if (name == "-") return 0f
        var n = semis.getValue(name[0])
        var rest = name.substring(1)
        if (rest.startsWith("#")) { n += 1; rest = rest.substring(1) }
        if (rest.startsWith("b")) { n -= 1; rest = rest.substring(1) }
        val midi = 12 * (rest.toInt() + 1) + n
        return (440.0 * 2.0.pow((midi - 69) / 12.0)).toFloat()
    }

    fun render(song: Song, sampleRate: Int): ShortArray {
        val eighth = (60f / song.bpm / 2f * sampleRate).toInt()
        val eighths = song.lead.sumOf { it.second }
        val total = eighth * eighths
        val mix = FloatArray(total)
        val duty = song.leadDuty

        var pos = 0
        for ((note, len) in song.lead) {
            voice(mix, pos, eighth * len, freq(note), sampleRate, if (duty >= 0.5f) 0.12f else 0.16f) { ph ->
                if (ph < duty) 1f else -1f
            }
            pos += eighth * len
        }
        pos = 0
        for ((note, len) in song.bass) {
            voice(mix, pos, eighth * len, freq(note), sampleRate, 0.30f) { ph -> 4f * abs(ph - 0.5f) - 1f }
            pos += eighth * len
        }
        // soft hi-hat on every off-beat eighth
        var lfsr = 0x4A5B
        val hatLen = (0.03f * sampleRate).toInt()
        for (i in 0 until eighths) {
            if (i % 2 == 0) continue
            val start = i * eighth
            for (j in 0 until hatLen) {
                if (start + j >= total) break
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
