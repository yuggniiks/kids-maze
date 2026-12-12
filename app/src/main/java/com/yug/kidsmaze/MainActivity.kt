package com.yug.kidsmaze

import android.app.Activity
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController

class MainActivity : Activity() {

    private lateinit var sfx: SoundFx
    private lateinit var prefs: Prefs
    private var inGame = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        sfx = SoundFx(this)
        sfx.enabled = prefs.sound
        sfx.musicEnabled = prefs.music
        showMenu()
    }

    private fun showMenu() {
        inGame = false
        setContentView(MenuView(this, prefs, sfx) { level -> startGame(level) })
        hideSystemBars()
    }

    private fun startGame(level: Level) {
        inGame = true
        setContentView(MazeView(this, level, prefs, sfx) { showMenu() })
        hideSystemBars()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (inGame) {
            showMenu()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        window.insetsController?.let {
            it.hide(WindowInsets.Type.systemBars())
            it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onResume() {
        super.onResume()
        sfx.resumeMusic()
    }

    override fun onPause() {
        sfx.pauseMusic()
        super.onPause()
    }

    override fun onDestroy() {
        sfx.release()
        super.onDestroy()
    }
}
