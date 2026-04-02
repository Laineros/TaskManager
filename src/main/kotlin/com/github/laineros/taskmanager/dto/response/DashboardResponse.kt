package com.github.laineros.taskmanager.dto.response

data class DashboardResponse(
    val user: UserResponse,
    val totalTasks: Long,
    val completedTasks: Long,
    val activeTasks: Long,
)
