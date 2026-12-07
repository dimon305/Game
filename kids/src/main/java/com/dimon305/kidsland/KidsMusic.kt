package com.dimon305.kidsland

import android.content.Context
import android.content.SharedPreferences
import android.media.MediaPlayer

object KidsMusic {

    private const val PREFS = "kids_settings"
    private const val KEY_ENABLED = "music_enabled"

    private var player: MediaPlayer? = null
    private var tracks = intArrayOf()
    private var index = 0
    private var appContext: Context? = null

    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (enabled) start(context) else stop()
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun start(context: Context) {
        if (!isEnabled(context)) return
        appContext = context.applicationContext
        if (tracks.isEmpty()) {
            tracks = intArrayOf(R.raw.music_monkeys, R.raw.music_duck, R.raw.music_carefree)
        }
        if (player?.isPlaying == true) return
        try {
            val p = player ?: MediaPlayer.create(context.applicationContext, tracks[index]).also {
                it.setOnCompletionListener {
                    index = (index + 1) % tracks.size
                    player?.release()
                    player = null
                    appContext?.let { ctx -> start(ctx) }
                }
                player = it
            }
            p.start()
        } catch (_: Exception) {
        }
    }

    fun pause() {
        try {
            if (player?.isPlaying == true) player?.pause()
        } catch (_: Exception) {
        }
    }

    fun resume() {
        try {
            player?.start()
        } catch (_: Exception) {
        }
    }

    fun stop() {
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }
}
