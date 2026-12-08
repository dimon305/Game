package com.dimon305.kidsland

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.dimon305.kidsland.databinding.ActivityColorsBinding
import com.google.android.material.button.MaterialButton
import kotlin.random.Random

class ColorsGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityColorsBinding
    private var targetName = ""
    private var targetRes = ""
    private var round = 0
    private var locked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityColorsBinding.inflate(layoutInflater)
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
            KidsSpeech.speak("Молодец! Ты знаешь все цвета!")
            KidsStars.add(this, "colors", 2)
            binding.task.text = "🎉 Ты знаешь все цвета! +2 ⭐"
            binding.balloonsRow.removeAllViews()
            binding.grid.postDelayed({ finish() }, 2600)
            return
        }

        val colors = KidsData.colorNames.shuffled()
        targetName = colors[0].first
        targetRes = colors[0].second
        binding.task.text = "Найди $targetName шарик!"
        KidsSpeech.speak("Найди ${targetName.lowercase()} шарик")

        binding.balloonsRow.removeAllViews()
        val dp = resources.displayMetrics.density
        colors.take(3).forEach { (name, res) ->
            val btn = MaterialButton(this).apply {
                backgroundTintList = android.content.res.ColorStateList.valueOf(getColor(
                    resources.getIdentifier(res, "color", packageName)))
                cornerRadius = (36 * dp).toInt()
                text = "　🎈　"
                textSize = 30f
                layoutParams = LinearLayout.LayoutParams(0, (150 * dp).toInt(), 1f).apply {
                    setMargins((6 * dp).toInt(), 0, (6 * dp).toInt(), 0)
                }
                setOnClickListener { onAnswer(name) }
            }
            binding.balloonsRow.addView(btn)
        }
    }

    private fun onAnswer(name: String) {
        if (locked) return
        locked = true
        if (name == targetName) {
            KidsSound.play("correct")
            KidsSpeech.speak("Да! Это ${targetName.lowercase()} шарик")
            binding.task.text = "Да! Это $targetName 🎉"
            binding.grid.postDelayed({ nextRound() }, 800)
        } else {
            KidsSound.play("wrong")
            KidsSpeech.speak("Это ${name.lowercase()} шарик")
            binding.task.text = "Это $name. А где $targetName?"
            binding.grid.postDelayed({ locked = false }, 900)
        }
    }
}
