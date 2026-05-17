package com.example.myapplication

import org.w3c.dom.Comment

data class Course(
    val id: Int,
    val name: String,
    val teacher: String,
    val price: String,
    val avatarRes: Int,
    val rating: Double,
    val commentsCount: Int,
    val membersCount: Int,
    val commentsList: List<String>,
    var isEnrolled: Boolean = false
)