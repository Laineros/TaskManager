package com.github.laineros.taskmanager.dto.mapper

import com.github.laineros.taskmanager.dto.response.TaskResponse
import com.github.laineros.taskmanager.dto.response.UserResponse
import com.github.laineros.taskmanager.model.Task
import com.github.laineros.taskmanager.model.User

fun User.toResponse(): UserResponse = UserResponse(
    id = id,
    name = name,
    email = email,
)

fun Task.toResponse(): TaskResponse = TaskResponse(
    id = id,
    userId = userId,
    title = title,
    deadline = deadline,
    completed = completed,
)
