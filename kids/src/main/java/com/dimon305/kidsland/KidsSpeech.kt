package com.dimon305.kidsland

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

object KidsSpeech {

    private var tts: TextToSpeech? = null
    private var ready = false

    fun init(context: Context) {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                val ru = Locale("ru", "RU")
                if (tts?.isLanguageAvailable(ru) ?: TextToSpeech.LANG_NOT_SUPPORTED >= TextToSpeech.LANG_AVAILABLE) {
                    tts?.language = ru
                } else {
                    tts?.language = Locale.getDefault()
                }
            }
        }
    }

    fun speak(text: String) {
        if (!ready) return
        tts?.setPitch(1.25f)
        tts?.setSpeechRate(0.95f)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kidsland")
    }
}
