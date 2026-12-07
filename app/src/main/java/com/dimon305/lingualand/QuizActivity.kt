package com.dimon305.lingualand

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.dimon305.lingualand.databinding.ActivityQuizBinding
import com.google.android.material.button.MaterialButton

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private lateinit var store: ProgressStore

    private var courseIndex = 0
    private var lessonIndex = 0
    private var position = 0
    private var correctCount = 0
    private var answered = false

    private val questions get() = CourseData.courses[courseIndex].lessons[lessonIndex].questions

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        courseIndex = intent.getIntExtra(EXTRA_COURSE, 0)
        lessonIndex = intent.getIntExtra(EXTRA_LESSON, 0)
        store = ProgressStore(this)

        binding.back.setOnClickListener { finish() }
        binding.continueButton.setOnClickListener { onNext() }

        showQuestion()
    }

    private fun showQuestion() {
        answered = false
        val question = questions[position]
        binding.counter.text = "Вопрос ${position + 1} из ${questions.size}"
        binding.quizProgress.max = questions.size
        binding.quizProgress.progress = position
        binding.question.text = question.text
        binding.feedback.text = ""
        binding.continueButton.visibility = View.GONE
        binding.options.removeAllViews()

        question.options.forEachIndexed { index, option ->
            val button = MaterialButton(this, null, R.attr.optionButtonStyle).apply {
                text = option
                isAllCaps = false
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (12 * resources.displayMetrics.density).toInt()
                }
            }
            button.setOnClickListener { onAnswer(button, index) }
            binding.options.addView(button)
        }
    }

    private fun onAnswer(button: MaterialButton, index: Int) {
        if (answered) return
        answered = true
        val correct = questions[position].correct
        val green = ContextCompat.getColor(this, R.color.duo_green)
        val red = ContextCompat.getColor(this, R.color.duo_red)

        if (index == correct) {
            correctCount++
            button.backgroundTintList = ColorStateList.valueOf(green)
            button.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            binding.feedback.text = "Правильно! 🎉"
            binding.feedback.setTextColor(green)
        } else {
            button.backgroundTintList = ColorStateList.valueOf(red)
            button.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            val rightButton = binding.options.getChildAt(correct) as MaterialButton
            rightButton.backgroundTintList = ColorStateList.valueOf(green)
            rightButton.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            binding.feedback.text = "Правильный ответ подсвечен"
            binding.feedback.setTextColor(red)
        }

        for (i in 0 until binding.options.childCount) {
            binding.options.getChildAt(i).isEnabled = false
        }
        binding.quizProgress.progress = position + 1
        binding.continueButton.visibility = View.VISIBLE
        binding.continueButton.text =
            if (position == questions.size - 1) "ЗАВЕРШИТЬ" else getString(R.string.continue_button)
    }

    private fun onNext() {
        if (position == questions.size - 1) {
            store.markLessonDone(courseIndex, lessonIndex)
            store.addXp(correctCount * XP_PER_CORRECT)
            ResultActivity.start(this, courseIndex, lessonIndex, correctCount, questions.size)
            finish()
        } else {
            position++
            showQuestion()
        }
    }

    companion object {
        private const val EXTRA_COURSE = "course"
        private const val EXTRA_LESSON = "lesson"
        private const val XP_PER_CORRECT = 10

        fun start(context: Context, courseIndex: Int, lessonIndex: Int) {
            context.startActivity(
                Intent(context, QuizActivity::class.java)
                    .putExtra(EXTRA_COURSE, courseIndex)
                    .putExtra(EXTRA_LESSON, lessonIndex)
            )
        }
    }
}
