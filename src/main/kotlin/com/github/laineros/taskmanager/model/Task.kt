package com.github.laineros.taskmanager.model

import java.time.LocalDate

data class Task(
    val id: Long,
    val userId: Long,
    val title: String,
    val deadline: LocalDate?,
    val completed: Boolean = false,
)
