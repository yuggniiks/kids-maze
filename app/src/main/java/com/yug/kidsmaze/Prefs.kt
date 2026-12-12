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

    var music: Boolean
        get() = sp.getBoolean("music", true)
        set(v) = sp.edit().putBoolean("music", v).apply()

    fun solved(level: Level): Int = sp.getInt("solved_${level.name}", 0)

    fun addSolved(level: Level) {
        sp.edit().putInt("solved_${level.name}", solved(level) + 1).apply()
    }
}
