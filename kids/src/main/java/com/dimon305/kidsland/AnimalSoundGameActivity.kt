package com.dimon305.kidsland

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.dimon305.kidsland.databinding.ActivityAnimalSoundBinding
import com.google.android.material.button.MaterialButton
import kotlin.random.Random

class AnimalSoundGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnimalSoundBinding
    private var current: KidAnimal? = null
    private var round = 0
    private var locked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnimalSoundBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.back.setOnClickListener { finish() }
        binding.replay.setOnClickListener {
            current?.let { KidsSound.playAnimal(it) }
        }
        nextRound()
    }

    private fun nextRound() {
        locked = false
        round++
        if (round > 8) {
            KidsSound.play("win")
            KidsFx.celebrate(this)
            KidsSpeech.speak("Молодец! Ты знаешь все голоса!")
            KidsStars.add(this, "sound", 2)
            binding.task.text = "🎉 Ты знаешь все голоса! +2 ⭐"
            binding.optionsRow.removeAllViews()
            binding.grid.postDelayed({ finish() }, 2600)
            return
        }

        val correct = KidsData.soundingAnimals.random()
        current = correct
        binding.task.text = "Кто так говорит?"
        KidsSpeech.speak("Послушай, кто так говорит?")

        binding.optionsRow.removeAllViews()
        val dp = resources.displayMetrics.density
        val wrong = KidsData.animals.filter { it.key != correct.key }.shuffled().take(2)
        val options = (wrong + correct).shuffled()

        options.forEach { animal ->
            val iv = ImageView(this).apply {
                val id = resources.getIdentifier(KidsData.drawableRes(animal.key), "drawable", packageName)
                setImageResource(id)
                adjustViewBounds = true
                maxHeight = (130 * dp).toInt()
                setPadding((6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt())
                setOnClickListener { onAnswer(animal) }
            }
            binding.optionsRow.addView(iv, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }

        binding.grid.postDelayed({ KidsSound.playAnimal(correct) }, 400)
    }

    private fun onAnswer(animal: KidAnimal) {
        if (locked) return
        locked = true
        if (animal.key == current?.key) {
            KidsSound.play("correct")
            KidsSpeech.speak("Да! Это ${animal.ruName}")
            binding.task.text = "Да! Это ${animal.ruName} 🎉"
            binding.grid.postDelayed({ nextRound() }, 900)
        } else {
            KidsSound.play("wrong")
            binding.task.text = "Это ${animal.ruName}. Слушай ещё!"
            binding.grid.postDelayed({
                locked = false
                current?.let { KidsSound.playAnimal(it) }
            }, 1000)
        }
    }
}
