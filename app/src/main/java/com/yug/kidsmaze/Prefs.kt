package com.yug.kidsmaze

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("maze_quest", Context.MODE_PRIVATE)

    var useArrows: Boolean
        get() = sp.getBoolean("use_arrows", false)
        set(v) = sp.edit().putBoolean("use_arrows", v).apply()

    var sound: Boolean
        get() = sp.getBoolean("sound", true)
        set(v) = sp.edit().putBoolean("sound", v).apply()

    /** 0 = off, otherwise song number. */
    var musicTrack: Int
        get() = sp.getInt("music_track", if (sp.getBoolean("music", true)) 1 else 0)
        set(v) = sp.edit().putInt("music_track", v).apply()

    /** Show the dotted trail of where the player has been. Off by default (harder). */
    var trail: Boolean
        get() = sp.getBoolean("trail", false)
        set(v) = sp.edit().putBoolean("trail", v).apply()

    fun solved(level: Level): Int = sp.getInt("solved_${level.name}", 0)

    fun addSolved(level: Level) {
        sp.edit().putInt("solved_${level.name}", solved(level) + 1).apply()
    }
}
