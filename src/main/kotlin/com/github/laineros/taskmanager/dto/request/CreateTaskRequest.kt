package com.github.laineros.taskmanager.dto.request

import jakarta.validation.constraints.FutureOrPresent
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import java.time.LocalDate

data class CreateTaskRequest(
    @field:Positive(message = "User id must be positive")
    val userId: Long,
    @field:NotBlank(message = "Title is required")
    val title: String,
    @field:FutureOrPresent(message = "Deadline must be today or in the future")
    val deadline: LocalDate?,
)
