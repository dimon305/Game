package com.dimon305.kidsland

import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.gridlayout.widget.GridLayout
import com.dimon305.kidsland.databinding.ActivityCountingBinding
import com.google.android.material.button.MaterialButton
import kotlin.random.Random

class CountingGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCountingBinding
    private var target = 3
    private var round = 0
    private var locked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCountingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.back.setOnClickListener { finish() }
        nextRound()
    }

    private fun nextRound() {
        locked = false
        round++
        if (round > 8) {
            KidsSound.play("win")
            KidsFx.celebrate(this)
            KidsSpeech.speak("Молодец! Ты посчитал всех зверят!")
            KidsStars.add(this, "counting", 2)
            binding.task.text = "🎉 Молодец! Ты посчитал всех зверят! +2 ⭐"
            binding.animalsGrid.removeAllViews()
            binding.optionsRow.removeAllViews()
            binding.grid.postDelayed({ finish() }, 2600)
            return
        }
        target = Random.nextInt(2, 11)
        binding.task.text = "Сколько зверят?"
        KidsSpeech.speak("Сколько тут зверят? Посчитай!")

        binding.animalsGrid.removeAllViews()
        val animal = KidsData.animals.random()
        val imgId = resources.getIdentifier(KidsData.drawableRes(animal.key), "drawable", packageName)
        val dp = resources.displayMetrics.density
        val params = GridLayout.LayoutParams().apply {
            width = (56 * dp).toInt()
            height = (72 * dp).toInt()
            rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED)
            setMargins((4 * dp).toInt(), (4 * dp).toInt(), (4 * dp).toInt(), (4 * dp).toInt())
        }
        repeat(target) {
            val iv = ImageView(this).apply { setImageResource(imgId) }
            binding.animalsGrid.addView(iv, params)
        }

        binding.optionsRow.removeAllViews()
        val answers = mutableListOf(target)
        while (answers.size < 3) {
            val v = Random.nextInt(1, 12)
            if (v !in answers) answers.add(v)
        }
        answers.shuffled().forEach { value ->
            val btn = MaterialButton(this, null, R.attr.optionButtonStyle).apply {
                text = value.toString()
                textSize = 22f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins((6 * dp).toInt(), 0, (6 * dp).toInt(), 0)
                }
                setOnClickListener { onAnswer(value) }
            }
            binding.optionsRow.addView(btn)
        }
    }

    private fun onAnswer(value: Int) {
        if (locked) return
        locked = true
        if (value == target) {
            KidsSound.play("correct")
            binding.grid.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
            KidsSpeech.speak("Правильно!")
            binding.task.text = "Правильно! 🎉"
            binding.grid.postDelayed({ nextRound() }, 800)
        } else {
            KidsSound.play("wrong")
            binding.task.text = "Посчитай ещё раз 🤔"
            binding.grid.postDelayed({ locked = false }, 700)
        }
    }
}
