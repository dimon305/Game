package com.dimon305.kidsland

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.dimon305.kidsland.databinding.ActivityPianoBinding
import com.google.android.material.button.MaterialButton
import kotlin.random.Random

class PianoGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPianoBinding
    private var keys: List<MaterialButton> = emptyList()

    private var simonSequence: MutableList<Int> = mutableListOf()
    private var simonInputIndex = 0
    private var simonActive = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPianoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.back.setOnClickListener { finish() }
        buildKeys()
        buildSongButtons()

        binding.freeModeButton.setOnClickListener { setMode(free = true) }
        binding.simonModeButton.setOnClickListener {
            setMode(free = false)
            binding.simonHint.text = "Нажми «Начать игру» 🎧"
        }
        binding.simonStart.setOnClickListener { startSimon() }
        setMode(free = true)
    }

    private fun buildKeys() {
        binding.keysRow.removeAllViews()
        val colors = listOf(
            R.color.kids_red, R.color.kids_sunny, R.color.kids_green, R.color.kids_sky,
            R.color.kids_purple, R.color.kids_pink, R.color.kids_sunny_dark, R.color.kids_sky_dark
        )
        val dp = resources.displayMetrics.density
        keys = KidsData.noteNames.mapIndexed { index, name ->
            MaterialButton(this, null, R.attr.optionButtonStyle).apply {
                text = name
                textSize = 15f
                backgroundTintList = android.content.res.ColorStateList.valueOf(getColor(colors[index]))
                layoutParams = LinearLayout.LayoutParams(0, (150 * dp).toInt(), 1f).apply {
                    setMargins((4 * dp).toInt(), 0, (4 * dp).toInt(), 0)
                }
                setOnClickListener {
                    if (simonActive) {
                        checkSimon(index)
                    } else {
                        KidsFx.press(it)
                        KidsSound.playNote(index)
                        KidsSpeech.speak(if (index == 7) "До" else KidsData.noteNames[index])
                    }
                }
            }
        }
        keys.forEach { binding.keysRow.addView(it) }
    }

    private fun buildSongButtons() {
        binding.songsPanel.removeAllViews()
        val dp = resources.displayMetrics.density
        KidsData.songs.forEach { (title, notes) ->
            val button = MaterialButton(this, null, R.attr.optionButtonStyle).apply {
                text = "▶ $title"
                textSize = 15f
                backgroundTintList = android.content.res.ColorStateList.valueOf(getColor(R.color.kids_green))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (8 * dp).toInt() }
                setOnClickListener { playSong(notes) }
            }
            binding.songsPanel.addView(button)
        }
    }

    private fun setMode(free: Boolean) {
        binding.songsPanel.visibility = if (free) View.VISIBLE else View.GONE
        binding.simonPanel.visibility = if (free) View.GONE else View.VISIBLE
    }

    private fun flashKey(index: Int) {
        val key = keys[index]
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(key, View.SCALE_X, 1f, 1.15f, 1f),
                ObjectAnimator.ofFloat(key, View.SCALE_Y, 1f, 1.15f, 1f)
            )
            duration = 250
            start()
        }
    }

    private fun playSong(notes: List<Int>) {
        notes.forEachIndexed { i, note ->
            binding.keysRow.postDelayed({
                KidsSound.playNote(note)
                flashKey(note)
            }, i * 500L)
        }
    }

    private fun startSimon() {
        simonSequence.clear()
        simonActive = true
        binding.simonHint.text = "Слушай и повторяй! 🎧"
        binding.keysRow.postDelayed({ addSimonStep() }, 300)
    }

    private fun addSimonStep() {
        simonSequence.add(Random.nextInt(8))
        simonInputIndex = 0
        binding.simonHint.text = "Уровень ${simonSequence.size}. Слушай..."
        binding.keysRow.postDelayed({ playSequence(0) }, 500)
    }

    private fun playSequence(i: Int) {
        if (i >= simonSequence.size) {
            binding.simonHint.text = "Твой ход! Повтори ${simonSequence.size} нот(ы)"
            return
        }
        val note = simonSequence[i]
        KidsSound.playNote(note)
        flashKey(note)
        binding.keysRow.postDelayed({ playSequence(i + 1) }, 700)
    }

    private fun checkSimon(index: Int) {
        KidsSound.playNote(index)
        if (simonSequence[simonInputIndex] != index) {
            KidsSound.play("wrong")
            simonActive = false
            binding.simonHint.text = "Ой! Было ${simonSequence.size} нот. Попробуй ещё!"
            return
        }
        simonInputIndex++
        if (simonInputIndex == simonSequence.size) {
            KidsSound.play("correct")
            binding.simonHint.text = "Верно! 🎉"
            if (simonSequence.size % 3 == 0) KidsStars.add(this, "piano", 1)
            binding.keysRow.postDelayed({ addSimonStep() }, 900)
        }
    }
}
