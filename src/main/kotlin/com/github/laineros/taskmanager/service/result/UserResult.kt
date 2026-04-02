package com.github.laineros.taskmanager.service.result

import com.github.laineros.taskmanager.model.User

sealed class UserResult {
    data class Success(val user: User) : UserResult()
    data object NotFound : UserResult()
    data object EmailAlreadyExists : UserResult()
}
