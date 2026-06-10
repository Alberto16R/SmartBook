package com.cecar.smartbook.data.remote.services

import com.cecar.smartbook.data.remote.api.ApiRoutes
import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.data.remote.dto.users.ProfileDto
import com.cecar.smartbook.data.remote.dto.users.UserDto
import io.ktor.client.call.body
import io.ktor.client.request.get
import com.cecar.smartbook.data.remote.request.users.CreateUserRequest
import com.cecar.smartbook.data.remote.response.BaseMessageResponse
import io.ktor.client.request.setBody
import io.ktor.client.request.post
import com.cecar.smartbook.data.remote.request.users.UpdateUserRequest
import io.ktor.client.request.put
import io.ktor.client.request.patch

class UserServiceImpl :
    UserService {

    override suspend fun getUsers():
            List<UserDto> {

        return HttpClientProvider
            .client
            .get(ApiRoutes.USERS)
            .body()
    }

    override suspend fun getProfile():
            ProfileDto {

        return HttpClientProvider
            .client
            .get("${ApiRoutes.USERS}/perfil")
            .body()
    }

    override suspend fun createUser(
        request: CreateUserRequest
    ): BaseMessageResponse {

        return HttpClientProvider
            .client
            .post(ApiRoutes.USERS) {

                setBody(request)
            }
            .body()
    }

    override suspend fun updateUser(
        id: Int,
        request: UpdateUserRequest
    ): BaseMessageResponse {

        return HttpClientProvider
            .client
            .put("${ApiRoutes.USERS}/$id") {

                setBody(request)
            }
            .body()
    }

    override suspend fun changeUserStatus(
        id: Int
    ): BaseMessageResponse {

        return HttpClientProvider
            .client
            .patch("${ApiRoutes.USERS}/$id/estado")
            .body()
    }
}