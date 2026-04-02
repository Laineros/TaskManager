package com.github.laineros.taskmanager.service

import com.github.laineros.taskmanager.dto.response.DashboardResponse
import com.github.laineros.taskmanager.dto.response.TaskResponse
import com.github.laineros.taskmanager.dto.mapper.toResponse
import com.github.laineros.taskmanager.repository.TaskRepository
import com.github.laineros.taskmanager.service.result.TaskResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class TaskService(
    private val taskRepository: TaskRepository,
    private val userService: UserService,
) {
    suspend fun createTask(userId: Long, title: String, deadline: LocalDate?): TaskResult {
        val user = userService.requireUser(userId) ?: return TaskResult.UserNotFound
        delay(10)
        return TaskResult.Success(
            taskRepository.save(
                userId = user.id,
                title = title.trim(),
                deadline = deadline,
            ),
        )
    }

    suspend fun getTaskById(id: Long): TaskResult {
        delay(10)
        return taskRepository.findById(id)?.let(TaskResult::Success) ?: TaskResult.NotFound
    }

    suspend fun completeTask(id: Long): TaskResult {
        val task = taskRepository.findById(id) ?: return TaskResult.NotFound
        val updated = task.copy(completed = true)
        delay(10)
        return TaskResult.Success(taskRepository.update(updated))
    }

    suspend fun deleteTask(id: Long): TaskResult {
        val task = taskRepository.findById(id) ?: return TaskResult.NotFound
        delay(10)
        taskRepository.deleteById(id)
        return TaskResult.Success(task)
    }

    suspend fun getDashboard(userId: Long): DashboardResponse = coroutineScope {
        val userDeferred = async(Dispatchers.Default) { userService.requireUser(userId) }
        val totalDeferred = async(Dispatchers.Default) { withContext(Dispatchers.Default) { taskRepository.countByUserId(userId) } }
        val completedDeferred = async(Dispatchers.Default) { withContext(Dispatchers.Default) { taskRepository.countCompletedByUserId(userId) } }

        val user = userDeferred.await() ?: throw NoSuchElementException("User with id=$userId not found")
        val total = totalDeferred.await()
        val completed = completedDeferred.await()

        DashboardResponse(
            user = user.toResponse(),
            totalTasks = total,
            completedTasks = completed,
            activeTasks = total - completed,
        )
    }

    fun streamTasks(userId: Long): Flow<TaskResponse> = flow {
        while (true) {
            val tasks = taskRepository.findByUserId(userId).map { it.toResponse() }
            for (task in tasks) {
                emit(task)
            }
            delay(3000)
        }
    }
}
