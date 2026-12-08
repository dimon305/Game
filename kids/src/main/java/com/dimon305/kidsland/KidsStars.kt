package com.dimon305.kidsland

import android.content.Context

object KidsStars {

    private const val PREFS = "kids_stars"

    fun add(context: Context, game: String, stars: Int) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit().putInt(game, p.getInt(game, 0) + stars).apply()
    }

    fun get(context: Context, game: String): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(game, 0)

    fun total(context: Context): Int {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return p.all.values.filterIsInstance<Int>().sum()
    }
}
