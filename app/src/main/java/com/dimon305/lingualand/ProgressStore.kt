package com.dimon305.lingualand

import android.content.Context

class ProgressStore(context: Context) {

    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)

    fun totalXp(): Int = prefs.getInt("xp", 0)

    fun addXp(xp: Int) {
        prefs.edit().putInt("xp", totalXp() + xp).apply()
    }

    fun isLessonDone(courseIndex: Int, lessonIndex: Int): Boolean =
        prefs.getBoolean("done_${courseIndex}_$lessonIndex", false)

    fun markLessonDone(courseIndex: Int, lessonIndex: Int) {
        prefs.edit().putBoolean("done_${courseIndex}_$lessonIndex", true).apply()
    }

    fun doneLessonsInCourse(courseIndex: Int): Int =
        CourseData.courses[courseIndex].lessons.indices.count { isLessonDone(courseIndex, it) }

    fun totalLessonsDone(): Int =
        CourseData.courses.indices.sumOf { course ->
            CourseData.courses[course].lessons.indices.count { isLessonDone(course, it) }
        }

    fun totalLessons(): Int =
        CourseData.courses.sumOf { it.lessons.size }
}
