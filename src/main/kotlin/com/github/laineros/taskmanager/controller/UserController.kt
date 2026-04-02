package com.github.laineros.taskmanager.controller

import com.github.laineros.taskmanager.dto.mapper.toResponse
import com.github.laineros.taskmanager.dto.request.CreateUserRequest
import com.github.laineros.taskmanager.dto.response.DashboardResponse
import com.github.laineros.taskmanager.dto.response.UserResponse
import com.github.laineros.taskmanager.service.TaskService
import com.github.laineros.taskmanager.service.UserService
import com.github.laineros.taskmanager.service.result.UserResult
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService,
    private val taskService: TaskService,
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun createUser(@Valid @RequestBody request: CreateUserRequest): UserResponse {
        return when (val result = userService.createUser(name = request.name, email = request.email)) {
            is UserResult.Success -> result.user.toResponse()
            UserResult.EmailAlreadyExists -> throw IllegalArgumentException("Email already exists")
            UserResult.NotFound -> throw IllegalStateException("Unexpected state")
        }
    }

    @GetMapping("/{id}")
    suspend fun getUser(@PathVariable id: Long): UserResponse {
        return when (val result = userService.getUserById(id)) {
            is UserResult.Success -> result.user.toResponse()
            UserResult.NotFound -> throw NoSuchElementException("User with id=$id not found")
            UserResult.EmailAlreadyExists -> throw IllegalStateException("Unexpected state")
        }
    }

    @GetMapping("/{id}/dashboard")
    suspend fun getUserDashboard(@PathVariable id: Long): DashboardResponse = taskService.getDashboard(id)
}
