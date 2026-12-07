package com.dimon305.kidsland

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.gridlayout.widget.GridLayout
import com.dimon305.kidsland.databinding.ActivityKidsMainBinding

class KidsMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKidsMainBinding

    private data class Game(
        val title: String,
        val subtitle: String,
        val animalKey: String,
        val starsKey: String,
        val color: Int,
        val target: Class<*>
    )

    private val games = listOf(
        Game("Найди пару", "Memory со зверятами", "panda", "memory", R.color.kids_pink, MemoryGameActivity::class.java),
        Game("Пианино", "Играй мелодии", "parrot", "piano", R.color.kids_sunny, PianoGameActivity::class.java),
        Game("Посчитай", "Сколько зверят?", "rabbit", "counting", R.color.kids_green, CountingGameActivity::class.java),
        Game("Цвета", "Найди шарик", "parrot", "colors", R.color.kids_red, ColorsGameActivity::class.java),
        Game("Чей голос?", "Угадай зверя", "dog", "sound", R.color.kids_purple, AnimalSoundGameActivity::class.java),
        Game("Пузыри", "Лопай шарики", "narwhal", "pop", R.color.kids_teal, PopGameActivity::class.java),
        Game("Кто лишний?", "Найди отличие", "penguin", "oddone", R.color.kids_sunny_dark, OddOneGameActivity::class.java),
        Game("Найди тень", "Подбери силуэт", "hippo", "shadow", R.color.kids_sky_dark, ShadowGameActivity::class.java),
        Game("Размеры", "Большой и маленький", "elephant", "size", R.color.kids_orange, SizeGameActivity::class.java)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKidsMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.musicToggle.setOnClickListener {
            val enabled = !KidsMusic.isEnabled(this)
            KidsMusic.setEnabled(this, enabled)
            updateMusicToggle()
        }
        binding.aboutButton.setOnClickListener { startActivity(Intent(this, AboutActivity::class.java)) }

        games.forEach { addGameCard(it) }
        KidsSpeech.init(this)

        var delay = 0L
        for (i in 0 until binding.gamesGrid.childCount) {
            val child = binding.gamesGrid.getChildAt(i)
            child.scaleX = 0f
            child.scaleY = 0f
            child.animate().scaleX(1f).scaleY(1f).setStartDelay(delay).setDuration(260)
                .setInterpolator(android.view.animation.OvershootInterpolator()).start()
            delay += 70
        }
    }

    override fun onResume() {
        super.onResume()
        KidsMusic.start(this)
        updateMusicToggle()
        binding.starsText.text = getString(R.string.kids_xp_format, KidsStars.total(this))
    }

    override fun onPause() {
        super.onPause()
        KidsMusic.pause()
    }

    private fun updateMusicToggle() {
        binding.musicToggle.text = if (KidsMusic.isEnabled(this)) "🔊" else "🔇"
    }

    private fun addGameCard(game: Game) {
        val dp = resources.displayMetrics.density

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_card)
            elevation = 3 * dp
            setPadding((14 * dp).toInt(), (18 * dp).toInt(), (14 * dp).toInt(), (14 * dp).toInt())
            setOnClickListener {
                KidsSound.play("select")
                KidsFx.press(it)
                KidsSpeech.speak(game.title)
                startActivity(Intent(this@KidsMainActivity, game.target))
            }
        }

        val image = ImageView(this).apply {
            val id = resources.getIdentifier(KidsData.drawableRes(game.animalKey), "drawable", packageName)
            setImageResource(id)
            adjustViewBounds = true
            maxHeight = (110 * dp).toInt()
        }
        card.addView(image, LinearLayout.LayoutParams(
            (120 * dp).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { gravity = Gravity.CENTER })

        card.addView(TextView(this).apply {
            text = game.title
            textSize = 20f
            setTextColor(getColor(game.color))
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        card.addView(TextView(this).apply {
            text = game.subtitle
            textSize = 13f
            setTextColor(getColor(R.color.kids_text_soft))
            gravity = Gravity.CENTER
        })
        card.addView(TextView(this).apply {
            id = View.generateViewId()
            text = "⭐ ${KidsStars.get(this@KidsMainActivity, game.starsKey)}"
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, (6 * dp).toInt(), 0, 0)
        })

        val params = GridLayout.LayoutParams().apply {
            width = 0
            height = LinearLayout.LayoutParams.WRAP_CONTENT
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            rowSpec = GridLayout.spec(GridLayout.UNDEFINED)
            setMargins((8 * dp).toInt(), (8 * dp).toInt(), (8 * dp).toInt(), (8 * dp).toInt())
        }
        binding.gamesGrid.addView(card, params)
    }
}
