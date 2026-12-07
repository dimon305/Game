package com.dimon305.kidsland

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.dimon305.kidsland.databinding.ActivityAboutBinding

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.back.setOnClickListener { finish() }
        binding.credits.text = """
            Ассеты, использованные в приложении:

            🐻 Картинки зверят — Animal Pack Redux (Kenney.nl), лицензия CC0

            🎵 Музыка — Kevin MacLeod (incompetech.com), лицензия CC BY 4.0:
            • Monkeys Spinning Monkeys
            • Fluffing a Duck
            • Carefree

            🔊 Интерфейсные звуки — Interface Sounds (Kenney.nl), CC0
            🐮 Голоса животных — Baby Animals Sounds Pack (OpenGameArt.org), CC0
            🎹 Ноты фортепиано — публичное достояние (pffy/wav-piano-sound)

            Приложение KidsLand сделано с ❤️
        """.trimIndent()
    }
}
