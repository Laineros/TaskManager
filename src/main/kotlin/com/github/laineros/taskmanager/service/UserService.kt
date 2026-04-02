package com.github.laineros.taskmanager.service

import com.github.laineros.taskmanager.model.User
import com.github.laineros.taskmanager.repository.UserRepository
import com.github.laineros.taskmanager.service.result.UserResult
import kotlinx.coroutines.delay
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository,
) {
    suspend fun createUser(name: String, email: String): UserResult {
        delay(10)
        if (userRepository.findByEmail(email) != null) {
            return UserResult.EmailAlreadyExists
        }
        return UserResult.Success(userRepository.save(name = name.trim(), email = email.trim()))
    }

    suspend fun getUserById(id: Long): UserResult {
        delay(10)
        return userRepository.findById(id)?.let(UserResult::Success) ?: UserResult.NotFound
    }

    suspend fun requireUser(id: Long): User? {
        delay(10)
        return userRepository.findById(id)
    }
}
