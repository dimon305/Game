package com.dimon305.lingualand

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dimon305.lingualand.databinding.ActivityLessonsBinding
import com.dimon305.lingualand.databinding.ItemLessonBinding

class LessonListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLessonsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLessonsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val courseIndex = intent.getIntExtra(EXTRA_COURSE, 0)
        val course = CourseData.courses[courseIndex]

        binding.title.text = "${course.emoji} ${course.title}"
        binding.back.setOnClickListener { finish() }

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = LessonAdapter(courseIndex, course.lessons.size) { lessonIndex ->
            QuizActivity.start(this, courseIndex, lessonIndex)
        }
    }

    class LessonAdapter(
        private val courseIndex: Int,
        private val lessonCount: Int,
        private val onClick: (Int) -> Unit
    ) : RecyclerView.Adapter<LessonAdapter.Holder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val binding = ItemLessonBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return Holder(binding, courseIndex, onClick)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(position, lessonCount)

        override fun getItemCount() = lessonCount

        class Holder(
            private val binding: ItemLessonBinding,
            private val courseIndex: Int,
            private val onClick: (Int) -> Unit
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(lessonIndex: Int, lessonCount: Int) {
                val context = binding.root.context
                val store = ProgressStore(context)
                val lesson = CourseData.courses[courseIndex].lessons[lessonIndex]
                val done = store.isLessonDone(courseIndex, lessonIndex)
                binding.name.text = "Урок ${lessonIndex + 1} · ${lesson.title}"
                binding.status.text = if (done) "✓" else (lessonIndex + 1).toString()
                binding.status.setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (done) R.color.duo_green else R.color.text_gray
                    )
                )
                binding.count.text = "Вопросов: ${lesson.questions.size}"
                binding.root.setOnClickListener { onClick(lessonIndex) }
            }
        }
    }

    companion object {
        private const val EXTRA_COURSE = "course"

        fun start(context: Context, courseIndex: Int) {
            context.startActivity(
                Intent(context, LessonListActivity::class.java).putExtra(EXTRA_COURSE, courseIndex)
            )
        }
    }
}
