package com.dimon305.kidsland

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.gridlayout.widget.GridLayout
import com.dimon305.kidsland.databinding.ActivityMemoryBinding
import kotlin.random.Random

class MemoryGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMemoryBinding

    private data class Card(val animalKey: String, val view: FrameLayout, val face: ImageView, val back: TextView) {
        var revealed = false
        var matched = false
    }

    private var cards: List<Card> = emptyList()
    private var firstOpen: Card? = null
    private var lockInput = false
    private var pairsFound = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMemoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.back.setOnClickListener { finish() }
        binding.restart.setOnClickListener { newGame() }
        KidsSpeech.speak("Найди пару каждому зверёнку!")
        newGame()
    }

    private fun newGame() {
        pairsFound = 0
        firstOpen = null
        lockInput = false
        binding.progress.text = "Пары: 0 из 6"
        binding.grid.removeAllViews()

        val pool = KidsData.animals.map { it.key }.shuffled().take(6)
        val deck = (pool + pool).shuffled(Random(System.currentTimeMillis()))

        val dp = resources.displayMetrics.density
        cards = deck.mapIndexed { _, key ->
            val cardView = FrameLayout(this).apply {
                setBackgroundResource(R.drawable.bg_card_back)
                elevation = 2 * dp
            }
            val backText = TextView(this).apply {
                text = "?"
                textSize = 34f
                setTextColor(getColor(R.color.white))
                gravity = Gravity.CENTER
            }
            val face = ImageView(this).apply {
                val id = resources.getIdentifier(KidsData.drawableRes(key), "drawable", packageName)
                setImageResource(id)
                adjustViewBounds = true
                visibility = View.GONE
                setPadding((8 * dp).toInt(), (8 * dp).toInt(), (8 * dp).toInt(), (8 * dp).toInt())
            }
            cardView.addView(backText, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
            cardView.addView(face, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER))

            val card = Card(key, cardView, face, backText)
            cardView.setOnClickListener { onCardTap(card) }
            card
        }

        val params = GridLayout.LayoutParams().apply {
            width = 0
            height = (110 * dp).toInt()
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            rowSpec = GridLayout.spec(GridLayout.UNDEFINED)
            setMargins((6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt())
        }
        cards.forEach { binding.grid.addView(it.view, params) }
    }

    private fun onCardTap(card: Card) {
        if (lockInput || card.matched || card.revealed) return
        reveal(card)
        KidsSound.play("click")

        val first = firstOpen
        if (first == null) {
            firstOpen = card
            return
        }
        firstOpen = null
        if (first.animalKey == card.animalKey) {
            first.matched = true
            card.matched = true
            pairsFound++
            KidsSound.play("correct")
            bounce(first.view)
            bounce(card.view)
            binding.progress.text = "Пары: $pairsFound из 6"
            if (pairsFound == 6) onWin()
        } else {
            lockInput = true
            binding.grid.postDelayed({
                hide(first)
                hide(card)
                lockInput = false
            }, 750)
        }
    }

    private fun reveal(card: Card) {
        if (card.revealed) return
        card.revealed = true
        card.view.animate().rotationY(90f).setDuration(110).withEndAction {
            card.face.visibility = View.VISIBLE
            card.back.visibility = View.GONE
            card.view.rotationY = -90f
            card.view.animate().rotationY(0f).setDuration(110).start()
        }.start()
    }

    private fun hide(card: Card) {
        card.revealed = false
        card.view.animate().rotationY(90f).setDuration(110).withEndAction {
            card.face.visibility = View.GONE
            card.back.visibility = View.VISIBLE
            card.view.rotationY = -90f
            card.view.animate().rotationY(0f).setDuration(110).start()
        }.start()
    }

    private fun bounce(view: View) {
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.2f, 1f),
                ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.2f, 1f)
            )
            duration = 450
            start()
        }
    }

    private fun onWin() {
        KidsSound.play("win")
        KidsStars.add(this, "memory", 3)
        KidsFx.celebrate(this)
        KidsSpeech.speak("Молодец! Ты нашёл все пары!")
        binding.progress.text = "🎉 Ты нашёл все пары! +3 ⭐"
        binding.grid.postDelayed({ newGame() }, 3000)
    }
}
