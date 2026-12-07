package com.dimon305.kidsland

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.dimon305.kidsland.databinding.ActivitySizeBinding
import kotlin.random.Random

class SizeGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySizeBinding
    private var round = 0
    private var locked = false
    private var askBig = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySizeBinding.inflate(layoutInflater)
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
            KidsSpeech.speak("Молодец! Ты знаешь все размеры!")
            KidsStars.add(this, "size", 2)
            binding.task.text = "🎉 Ты знаешь все размеры! +2 ⭐"
            binding.sizeRow.removeAllViews()
            binding.grid.postDelayed({ finish() }, 2600)
            return
        }
        askBig = Random.nextBoolean()
        binding.task.text = if (askBig) "Кто большой?" else "Кто маленький?"
        KidsSpeech.speak(if (askBig) "Покажи большого зверёнка" else "Покажи маленького зверёнка")

        binding.sizeRow.removeAllViews()
        val dp = resources.displayMetrics.density
        val animal = KidsData.animals.random()
        val imgId = resources.getIdentifier(KidsData.drawableRes(animal.key), "drawable", packageName)
        val bigSize = if (askBig) 170 else 90
        val smallSize = if (askBig) 90 else 170

        listOf(bigSize to "big", smallSize to "small").forEach { (size, tag) ->
            val iv = ImageView(this).apply {
                setImageResource(imgId)
                this.tag = tag
                setOnClickListener { onPick(it.tag as String) }
            }
            binding.sizeRow.addView(iv, LinearLayout.LayoutParams(
                (size * dp).toInt(), (size * dp).toInt()
            ).apply { setMargins((10 * dp).toInt(), 0, (10 * dp).toInt(), 0) })
        }
    }

    private fun onPick(tag: String) {
        if (locked) return
        locked = true
        val want = if (askBig) "big" else "small"
        if (tag == want) {
            KidsSound.play("correct")
            KidsSpeech.speak("Правильно!")
            binding.task.text = "Правильно! 🎉"
            binding.grid.postDelayed({ nextRound() }, 800)
        } else {
            KidsSound.play("wrong")
            binding.task.text = "Попробуй ещё раз 🤔"
            binding.grid.postDelayed({ locked = false }, 700)
        }
    }
}
