package com.example.myapplication.ui.transform

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myapplication.Course
import com.example.myapplication.R

class TransformViewModel : ViewModel() {

    private val _courses = MutableLiveData<List<Course>>()

    val courses: LiveData<List<Course>> = _courses

    init {
        _courses.value = listOf(
            Course(
                id = 1,
                name = "Розробка на Kotlin",
                teacher = "1",
                price = "100",
                avatarRes = R.drawable.avatar_1,
                rating = 4.9,
                commentsCount = 142,
                membersCount = 2500,
                commentsList = listOf(
                    "10/10",
                    "Братан це просто тєма я тобі кажу"
                )
            ),
            Course(
                id = 2,
                name = "Основыи Node.js",
                teacher = "Зибіна Катерина",
                price = "670",
                avatarRes = R.drawable.avatar_2,
                rating = 4.7,
                commentsCount = 85,
                membersCount = 1100,
                commentsList = listOf(
                    "10/10",
                    "Братан це просто тєма я тобі кажу"
                )
            ),
            Course(
                id = 3,
                name = "Дизайн в Figma",
                teacher = "Валентин Стрикало",
                price = "33",
                avatarRes = R.drawable.avatar_3,
                rating = 4.5,
                commentsCount = 230,
                membersCount = 5000,
                commentsList = listOf(
                    "10/10",
                    "Братан це просто тєма я тобі кажу"
                )
            ),
            Course(
                id = 4,
                name = "Бази даних SQL",
                teacher = "Мазурова Мазурова",
                price = "350",
                avatarRes = R.drawable.avatar_4,
                rating = 4.8,
                commentsCount = 64,
                membersCount = 890,
                commentsList = listOf(
                    "10/10",
                    "Братан це просто тєма я тобі кажу"
                )
            )
        )
    }

    fun enrollInCourse(courseId: Int) {
        val currentList = _courses.value ?: return

        val updatedList = currentList.map { course ->
            if (course.id == courseId) {
                course.copy(isEnrolled = true)
            } else {
                course
            }
        }

        _courses.value = updatedList
    }
}