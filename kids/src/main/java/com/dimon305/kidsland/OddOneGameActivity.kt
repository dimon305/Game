package com.dimon305.kidsland

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.gridlayout.widget.GridLayout
import com.dimon305.kidsland.databinding.ActivityOddOneBinding
import kotlin.random.Random

class OddOneGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOddOneBinding
    private var round = 0
    private var locked = false
    private var oddKey = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOddOneBinding.inflate(layoutInflater)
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
            KidsSpeech.speak("Молодец! Ты нашёл всех лишних!")
            KidsStars.add(this, "oddone", 2)
            binding.task.text = "🎉 Ты нашёл всех лишних! +2 ⭐"
            binding.animalsGrid.removeAllViews()
            binding.grid.postDelayed({ finish() }, 2600)
            return
        }
        binding.task.text = "Кто здесь лишний?"
        KidsSpeech.speak("Найди зверёнка, который здесь лишний")

        val pair = KidsData.animals.shuffled().take(2)
        val odd = pair[0]
        val same = pair[1]
        oddKey = odd.key

        binding.animalsGrid.removeAllViews()
        val dp = resources.displayMetrics.density
        val sameId = resources.getIdentifier(KidsData.drawableRes(same.key), "drawable", packageName)
        val oddId = resources.getIdentifier(KidsData.drawableRes(odd.key), "drawable", packageName)

        val items = listOf(sameId, sameId, oddId, sameId).shuffled()
        val params = GridLayout.LayoutParams().apply {
            width = (78 * dp).toInt()
            height = (86 * dp).toInt()
            rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED)
            setMargins((6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt())
        }
        items.forEach { resId ->
            val iv = ImageView(this).apply {
                setImageResource(resId)
                setOnClickListener { onPick(resId == oddId) }
            }
            binding.animalsGrid.addView(iv, params)
        }
    }

    private fun onPick(correct: Boolean) {
        if (locked) return
        locked = true
        if (correct) {
            KidsSound.play("correct")
            KidsSpeech.speak("Правильно! ${KidsData.byKey(oddKey).ruName} не такой")
            binding.task.text = "Правильно! ${KidsData.byKey(oddKey).ruName} не такой 🎉"
            binding.grid.postDelayed({ nextRound() }, 900)
        } else {
            KidsSound.play("wrong")
            binding.task.text = "Попробуй ещё раз 🤔"
            binding.grid.postDelayed({ locked = false }, 700)
        }
    }
}
