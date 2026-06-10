package com.cecar.smartbook.data.remote.services

import com.cecar.smartbook.data.remote.dto.users.ProfileDto
import com.cecar.smartbook.data.remote.dto.users.UserDto
import com.cecar.smartbook.data.remote.request.users.CreateUserRequest
import com.cecar.smartbook.data.remote.response.BaseMessageResponse
import com.cecar.smartbook.data.remote.request.users.UpdateUserRequest

interface UserService {

    suspend fun getUsers():
            List<UserDto>

    suspend fun getProfile():
            ProfileDto

    suspend fun createUser(
        request: CreateUserRequest
    ): BaseMessageResponse

    suspend fun updateUser(
        id: Int,
        request: UpdateUserRequest
    ): BaseMessageResponse

    suspend fun changeUserStatus(
        id: Int
    ): BaseMessageResponse
}