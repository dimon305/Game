package com.dimon305.kidsland

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.dimon305.kidsland.databinding.ActivityShadowBinding
import kotlin.random.Random

class ShadowGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShadowBinding
    private var round = 0
    private var locked = false
    private var correctTag = ""

    private val shadowAnimals = listOf(
        "bear", "duck", "elephant", "frog", "giraffe", "hippo",
        "monkey", "owl", "penguin", "pig", "whale", "zebra"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShadowBinding.inflate(layoutInflater)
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
            KidsSpeech.speak("Молодец! Все тени найдены!")
            KidsStars.add(this, "shadow", 2)
            binding.task.text = "🎉 Все тени найдены! +2 ⭐"
            binding.animalRow.removeAllViews()
            binding.shadowRow.removeAllViews()
            binding.grid.postDelayed({ finish() }, 2600)
            return
        }
        binding.task.text = "Найди тень зверёнка"
        KidsSpeech.speak("Какая тень от этого зверёнка?")

        val chosen = shadowAnimals.shuffled().take(3)
        val correct = chosen[Random.nextInt(3)]
        correctTag = correct

        binding.animalRow.removeAllViews()
        val dp = resources.displayMetrics.density
        val imgId = resources.getIdentifier(KidsData.drawableRes(correct), "drawable", packageName)
        val animal = ImageView(this).apply { setImageResource(imgId) }
        binding.animalRow.addView(animal, LinearLayout.LayoutParams(
            (150 * dp).toInt(), (130 * dp).toInt()
        ))

        binding.shadowRow.removeAllViews()
        chosen.shuffled().forEach { key ->
            val shadowId = resources.getIdentifier("shadow_$key", "drawable", packageName)
            val iv = ImageView(this).apply {
                setImageResource(shadowId)
                tag = key
                setOnClickListener { onPick(it.tag as String) }
            }
            binding.shadowRow.addView(iv, LinearLayout.LayoutParams(0, (110 * dp).toInt(), 1f).apply {
                setMargins((6 * dp).toInt(), 0, (6 * dp).toInt(), 0)
            })
        }
    }

    private fun onPick(key: String) {
        if (locked) return
        locked = true
        if (key == correctTag) {
            KidsSound.play("correct")
            KidsSpeech.speak("Верно! Это ${KidsData.byKey(key).ruName}")
            binding.task.text = "Верно! Это ${KidsData.byKey(key).ruName} 🎉"
            binding.grid.postDelayed({ nextRound() }, 900)
        } else {
            KidsSound.play("wrong")
            binding.task.text = "Не та тень, попробуй ещё 🤔"
            binding.grid.postDelayed({ locked = false }, 700)
        }
    }
}
