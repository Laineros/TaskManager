package com.github.laineros.taskmanager.controller

import com.github.laineros.taskmanager.dto.mapper.toResponse
import com.github.laineros.taskmanager.dto.request.CreateTaskRequest
import com.github.laineros.taskmanager.dto.response.DashboardResponse
import com.github.laineros.taskmanager.dto.response.TaskResponse
import com.github.laineros.taskmanager.service.TaskService
import com.github.laineros.taskmanager.service.result.TaskResult
import jakarta.validation.Valid
import kotlinx.coroutines.flow.Flow
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/tasks")
class TaskController(
    private val taskService: TaskService,
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun createTask(@Valid @RequestBody request: CreateTaskRequest): TaskResponse {
        return when (val result = taskService.createTask(request.userId, request.title, request.deadline)) {
            is TaskResult.Success -> result.task.toResponse()
            TaskResult.NotFound -> throw IllegalStateException("Unexpected state")
            TaskResult.UserNotFound -> throw NoSuchElementException("User with id=${request.userId} not found")
        }
    }

    @GetMapping("/{id}")
    suspend fun getTask(@PathVariable id: Long): TaskResponse {
        return when (val result = taskService.getTaskById(id)) {
            is TaskResult.Success -> result.task.toResponse()
            TaskResult.NotFound -> throw NoSuchElementException("Task with id=$id not found")
            TaskResult.UserNotFound -> throw IllegalStateException("Unexpected state")
        }
    }

    @PatchMapping("/{id}/complete")
    suspend fun completeTask(@PathVariable id: Long): TaskResponse {
        return when (val result = taskService.completeTask(id)) {
            is TaskResult.Success -> result.task.toResponse()
            TaskResult.NotFound -> throw NoSuchElementException("Task with id=$id not found")
            TaskResult.UserNotFound -> throw IllegalStateException("Unexpected state")
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun deleteTask(@PathVariable id: Long) {
        when (taskService.deleteTask(id)) {
            is TaskResult.Success -> Unit
            TaskResult.NotFound -> throw NoSuchElementException("Task with id=$id not found")
            TaskResult.UserNotFound -> throw IllegalStateException("Unexpected state")
        }
    }

    @GetMapping("/user/{id}/dashboard")
    suspend fun getTaskDashboard(@PathVariable id: Long): DashboardResponse = taskService.getDashboard(id)

    @GetMapping("/user/{id}/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun streamTasks(@PathVariable id: Long): Flow<TaskResponse> = taskService.streamTasks(id)
}
