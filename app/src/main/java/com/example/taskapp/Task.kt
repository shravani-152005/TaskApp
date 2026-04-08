package com.example.taskapp

data class Task(
    val id: Int,
    val title: String,
    var isCompleted: Boolean = false
)