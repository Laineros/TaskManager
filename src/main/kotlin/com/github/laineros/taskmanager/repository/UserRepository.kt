package com.github.laineros.taskmanager.repository

import com.github.laineros.taskmanager.model.User
import org.springframework.stereotype.Repository
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@Repository
class UserRepository {
    private val sequence = AtomicLong(0)
    private val users = ConcurrentHashMap<Long, User>()

    fun save(name: String, email: String): User {
        val id = sequence.incrementAndGet()
        val user = User(id = id, name = name, email = email)
        users[id] = user
        return user
    }

    fun findById(id: Long): User? = users[id]

    fun findByEmail(email: String): User? = users.values.firstOrNull { it.email.equals(email, ignoreCase = true) }
}
