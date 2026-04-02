package com.github.laineros.taskmanager.dto.response

import java.time.LocalDate

data class TaskResponse(
    val id: Long,
    val userId: Long,
    val title: String,
    val deadline: LocalDate?,
    val completed: Boolean,
)
