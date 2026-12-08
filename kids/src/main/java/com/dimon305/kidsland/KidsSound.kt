package com.dimon305.kidsland

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

object KidsSound {

    private var pool: SoundPool? = null
    private val loaded = HashMap<String, Int>()
    private var appContext: Context? = null

    val noteRes = listOf(
        R.raw.piano_c1, R.raw.piano_d1, R.raw.piano_e1, R.raw.piano_f1,
        R.raw.piano_g1, R.raw.piano_a1, R.raw.piano_b1, R.raw.piano_c2
    )

    fun init(context: Context) {
        if (pool != null) return
        appContext = context.applicationContext
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        pool = SoundPool.Builder().setMaxStreams(5).setAudioAttributes(attrs).build()
    }

    private fun idOf(resName: String): Int {
        loaded[resName]?.let { return it }
        val ctx = appContext ?: return 0
        val resId = ctx.resources.getIdentifier(resName, "raw", ctx.packageName)
        if (resId == 0) return 0
        val id = pool!!.load(ctx, resId, 1)
        loaded[resName] = id
        return id
    }

    fun play(resName: String, volume: Float = 1f) {
        init(appContext ?: return)
        val id = idOf(resName)
        if (id != 0) pool?.play(id, volume, volume, 1, 0, 1f)
    }

    fun playNote(index: Int) {
        init(appContext ?: return)
        val id = idOf(appContext!!.resources.getResourceEntryName(noteRes[index]))
        if (id != 0) pool?.play(id, 1f, 1f, 1, 0, 1f)
    }

    fun playAnimal(animal: KidAnimal) {
        animal.voice?.let { play("voice_$it") }
    }
}
