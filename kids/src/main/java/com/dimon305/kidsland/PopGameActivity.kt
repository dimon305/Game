package com.dimon305.kidsland

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.dimon305.kidsland.databinding.ActivityPopBinding
import kotlin.random.Random

class PopGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPopBinding
    private val handler = Handler(Looper.getMainLooper())
    private var score = 0
    private var timeLeft = 30
    private var running = true

    private val spawnRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            spawnBubble()
            handler.postDelayed(this, 620)
        }
    }

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            timeLeft--
            binding.timer.text = "⏱ $timeLeft"
            if (timeLeft <= 0) {
                finishGame()
            } else {
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPopBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.back.setOnClickListener { finish() }
        KidsSpeech.speak("Лопай пузырьки!")
        handler.post(spawnRunnable)
        handler.post(tickRunnable)
    }

    private fun spawnBubble() {
        val dp = resources.displayMetrics.density
        val areaW = binding.bubbleArea.width
        val areaH = binding.bubbleArea.height
        if (areaW == 0 || areaH == 0) {
            handler.postDelayed(spawnRunnable, 300)
            return
        }
        val colors = listOf(
            R.color.balloon_red, R.color.balloon_blue, R.color.balloon_green,
            R.color.balloon_yellow, R.color.balloon_orange, R.color.balloon_purple
        )
        val size = (74 * dp).toInt()
        val bubble = ImageView(this).apply {
            setImageResource(R.drawable.bg_balloon)
            setColorFilter(ContextCompat.getColor(context, colors.random()))
            setOnClickListener {
                if (!running) return@setOnClickListener
                KidsSound.play("pop")
                KidsFx.press(it)
                score++
                binding.score.text = "🫧 $score"
                (it.parent as? FrameLayout)?.removeView(it)
            }
        }
        val x = Random.nextInt(0, (areaW - size).coerceAtLeast(1))
        val y = Random.nextInt(0, (areaH - size).coerceAtLeast(1))
        binding.bubbleArea.addView(bubble, FrameLayout.LayoutParams(size, size).apply {
            leftMargin = x
            topMargin = y
            gravity = Gravity.TOP or Gravity.START
        })
        handler.postDelayed({
            (bubble.parent as? FrameLayout)?.removeView(bubble)
        }, 1900)
    }

    private fun finishGame() {
        running = false
        handler.removeCallbacksAndMessages(null)
        binding.bubbleArea.removeAllViews()
        KidsSound.play("win")
        KidsFx.celebrate(this)
        KidsSpeech.speak("Молодец! Ты лопнул $score пузыриков!")
        KidsStars.add(this, "pop", 2)
        binding.task.text = "🎉 Ты лопнул $score пузыриков! +2 ⭐"
        binding.grid.postDelayed({ finish() }, 2600)
    }

    override fun onDestroy() {
        super.onDestroy()
        running = false
        handler.removeCallbacksAndMessages(null)
    }
}
