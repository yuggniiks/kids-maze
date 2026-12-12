package com.yug.kidsmaze

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.min

/**
 * Retro 8-bit style sound effects, synthesised as square / noise waves at start-up
 * (no audio files are shipped). Each effect is written to a small WAV in the cache
 * folder and played through SoundPool.
 */
class SoundFx(context: Context) {

    private class Note(
        val freq: Float,
        val dur: Float,
        val endFreq: Float = freq,
        val duty: Float = 0.5f,
        val noise: Boolean = false,
    )

    private val sampleRate = 22050
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val ids = HashMap<String, Int>()
    var enabled = true

    private var music: MediaPlayer? = null
    private var musicDir: File = context.cacheDir

    /** 0 = music off, 1..[trackCount] = song number. */
    var track = 0
        set(v) {
            if (v == field) return
            field = v
            loadTrack()
        }
    val trackCount = Chiptune.songs.size

    fun trackLabel(): String = if (track == 0) "Music OFF" else "Music $track"

    init {
        val dir = context.cacheDir
        register(dir, "step", listOf(Note(660f, 0.035f, 760f, 0.25f)), 0.5f)
        register(dir, "bump", listOf(Note(150f, 0.09f, 80f, 0.5f), Note(0f, 0.01f, noise = true)), 0.6f)
        register(dir, "click", listOf(Note(1250f, 0.03f, duty = 0.125f)), 0.5f)
        register(
            dir, "start",
            listOf(Note(392f, 0.07f), Note(523f, 0.07f), Note(659f, 0.07f), Note(784f, 0.12f)),
            0.45f,
        )
        register(dir, "hint", listOf(Note(400f, 0.25f, 1600f, 0.25f)), 0.4f)
        register(
            dir, "win",
            listOf(
                Note(523f, 0.09f), Note(659f, 0.09f), Note(784f, 0.09f), Note(1047f, 0.12f),
                Note(0f, 0.05f), Note(784f, 0.09f), Note(1047f, 0.35f, duty = 0.25f),
            ),
            0.5f,
        )
        // clear music rendered by older versions so tune changes take effect
        dir.listFiles()?.filter { it.name.startsWith("music_") }?.forEach { it.delete() }
    }

    fun play(name: String, volume: Float = 1f) {
        if (!enabled) return
        val id = ids[name] ?: return
        pool.play(id, volume, volume, 1, 0, 1f)
    }

    fun resumeMusic() {
        val m = music ?: return
        if (track > 0 && !m.isPlaying) m.start()
    }

    fun pauseMusic() {
        val m = music ?: return
        if (m.isPlaying) m.pause()
    }

    fun release() {
        pool.release()
        music?.release()
        music = null
    }

    private fun loadTrack() {
        music?.release()
        music = null
        if (track == 0) return
        try {
            val song = Chiptune.songs[track - 1]
            val file = File(musicDir, "music_$track.wav")
            if (!file.exists()) writeWav(file, Chiptune.render(song, sampleRate))
            music = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(file.path)
                isLooping = true
                setVolume(0.5f, 0.5f)
                prepare()
                start()
            }
        } catch (e: Exception) {
            music = null
        }
    }

    private fun register(dir: File, name: String, notes: List<Note>, gain: Float) {
        val pcm = synth(notes, gain)
        val file = File(dir, "sfx_$name.wav")
        writeWav(file, pcm)
        ids[name] = pool.load(file.path, 1)
    }

    private fun synth(notes: List<Note>, gain: Float): ShortArray {
        val total = notes.sumOf { (it.dur * sampleRate).toInt() }
        val out = ShortArray(total)
        var pos = 0
        var phase = 0f
        var lfsr = 0x7FFF
        for (n in notes) {
            val len = (n.dur * sampleRate).toInt()
            val attack = min(len, (0.003f * sampleRate).toInt()).coerceAtLeast(1)
            val releaseStart = (len * 0.7f).toInt()
            for (i in 0 until len) {
                val t = i.toFloat() / len
                val f = n.freq + (n.endFreq - n.freq) * t
                val env = when {
                    i < attack -> i.toFloat() / attack
                    i > releaseStart -> max(0f, 1f - (i - releaseStart).toFloat() / (len - releaseStart))
                    else -> 1f
                }
                val v: Float = if (n.noise) {
                    val bit = (lfsr xor (lfsr shr 1)) and 1
                    lfsr = (lfsr shr 1) or (bit shl 14)
                    if (lfsr and 1 == 1) 1f else -1f
                } else if (f <= 0f) {
                    0f
                } else {
                    phase += f / sampleRate
                    if (phase >= 1f) phase -= 1f
                    if (phase < n.duty) 1f else -1f
                }
                out[pos + i] = (v * env * gain * 0.6f * Short.MAX_VALUE).toInt().toShort()
            }
            pos += len
        }
        return out
    }

    private fun writeWav(file: File, pcm: ShortArray) {
        val dataLen = pcm.size * 2
        val buf = ByteBuffer.allocate(44 + dataLen).order(ByteOrder.LITTLE_ENDIAN)
        buf.put("RIFF".toByteArray())
        buf.putInt(36 + dataLen)
        buf.put("WAVE".toByteArray())
        buf.put("fmt ".toByteArray())
        buf.putInt(16)
        buf.putShort(1) // PCM
        buf.putShort(1) // mono
        buf.putInt(sampleRate)
        buf.putInt(sampleRate * 2)
        buf.putShort(2)
        buf.putShort(16)
        buf.put("data".toByteArray())
        buf.putInt(dataLen)
        for (s in pcm) buf.putShort(s)
        FileOutputStream(file).use { it.write(buf.array()) }
    }
}
