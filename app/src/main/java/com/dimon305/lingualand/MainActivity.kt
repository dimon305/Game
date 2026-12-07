package com.dimon305.lingualand

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dimon305.lingualand.databinding.ActivityMainBinding
import com.dimon305.lingualand.databinding.ItemCourseBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var store: ProgressStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        store = ProgressStore(this)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = CourseAdapter { courseIndex ->
            LessonListActivity.start(this, courseIndex)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshHeader()
        binding.recycler.adapter?.notifyDataSetChanged()
    }

    private fun refreshHeader() {
        binding.xpText.text = getString(R.string.xp_format, store.totalXp())
        val done = store.totalLessonsDone()
        val total = store.totalLessons()
        binding.progressText.text = getString(R.string.lessons_done_format, done, total)
        binding.totalProgress.max = total
        binding.totalProgress.progress = done
    }

    class CourseAdapter(
        private val onClick: (Int) -> Unit
    ) : RecyclerView.Adapter<CourseAdapter.Holder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val binding = ItemCourseBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return Holder(binding, onClick)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(position)

        override fun getItemCount() = CourseData.courses.size

        class Holder(
            private val binding: ItemCourseBinding,
            private val onClick: (Int) -> Unit
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(courseIndex: Int) {
                val context = binding.root.context
                val store = ProgressStore(context)
                val course = CourseData.courses[courseIndex]
                binding.emoji.text = course.emoji
                binding.title.text = course.title
                binding.subtitle.text = course.description
                val done = store.doneLessonsInCourse(courseIndex)
                val total = course.lessons.size
                binding.progressText.text = context.getString(R.string.lessons_done_format, done, total)
                binding.progress.max = total
                binding.progress.progress = done
                binding.root.setOnClickListener { onClick(courseIndex) }
            }
        }
    }
}
