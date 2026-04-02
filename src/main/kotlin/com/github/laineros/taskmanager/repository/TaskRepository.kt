package com.github.laineros.taskmanager.repository

import com.github.laineros.taskmanager.model.Task
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@Repository
class TaskRepository {
    private val sequence = AtomicLong(0)
    private val tasks = ConcurrentHashMap<Long, Task>()

    fun save(userId: Long, title: String, deadline: LocalDate?): Task {
        val id = sequence.incrementAndGet()
        val task = Task(id = id, userId = userId, title = title, deadline = deadline)
        tasks[id] = task
        return task
    }

    fun findById(id: Long): Task? = tasks[id]

    fun update(task: Task): Task {
        tasks[task.id] = task
        return task
    }

    fun deleteById(id: Long): Boolean = tasks.remove(id) != null

    fun countByUserId(userId: Long): Long = tasks.values.count { it.userId == userId }.toLong()

    fun countCompletedByUserId(userId: Long): Long = tasks.values.count { it.userId == userId && it.completed }.toLong()

    fun findByUserId(userId: Long): List<Task> = tasks.values.filter { it.userId == userId }.sortedBy { it.id }
}
