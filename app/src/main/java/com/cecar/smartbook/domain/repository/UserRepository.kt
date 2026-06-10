package com.cecar.smartbook.domain.repository

import com.cecar.smartbook.domain.model.Profile
import com.cecar.smartbook.domain.model.User

interface UserRepository {

    suspend fun getUsers():
            List<User>

    suspend fun getProfile():
            Profile

    suspend fun createUser(
        identificacion: String,
        nombres: String,
        email: String,
        password: String,
        rol: Int
    ): String

    suspend fun updateUser(
        id: Int,
        nombres: String,
        email: String,
        rol: Int,
        activo: Boolean
    ): String

    suspend fun changeUserStatus(
        id: Int
    ): String
}