package com.dimon305.lingualand

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.dimon305.lingualand.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val correct = intent.getIntExtra(EXTRA_CORRECT, 0)
        val total = intent.getIntExtra(EXTRA_TOTAL, 0)
        val xp = correct * 10

        binding.emoji.text = when {
            correct == total -> "🏆"
            correct * 2 >= total -> "🎉"
            else -> "💪"
        }
        binding.heading.text = when {
            correct == total -> "Идеально!"
            correct * 2 >= total -> "Отлично!"
            else -> "Хорошая попытка!"
        }
        binding.score.text = "Правильных ответов: $correct из $total"
        binding.xp.text = "+$xp XP"

        binding.toCourses.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
            finish()
        }
        binding.tryAgain.setOnClickListener {
            QuizActivity.start(
                this,
                intent.getIntExtra(EXTRA_COURSE, 0),
                intent.getIntExtra(EXTRA_LESSON, 0)
            )
            finish()
        }
    }

    companion object {
        private const val EXTRA_COURSE = "course"
        private const val EXTRA_LESSON = "lesson"
        private const val EXTRA_CORRECT = "correct"
        private const val EXTRA_TOTAL = "total"

        fun start(context: Context, courseIndex: Int, lessonIndex: Int, correct: Int, total: Int) {
            context.startActivity(
                Intent(context, ResultActivity::class.java)
                    .putExtra(EXTRA_COURSE, courseIndex)
                    .putExtra(EXTRA_LESSON, lessonIndex)
                    .putExtra(EXTRA_CORRECT, correct)
                    .putExtra(EXTRA_TOTAL, total)
            )
        }
    }
}
