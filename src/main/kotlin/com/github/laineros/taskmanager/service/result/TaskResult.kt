package com.github.laineros.taskmanager.service.result

import com.github.laineros.taskmanager.model.Task

sealed class TaskResult {
    data class Success(val task: Task) : TaskResult()
    data object NotFound : TaskResult()
    data object UserNotFound : TaskResult()
}
