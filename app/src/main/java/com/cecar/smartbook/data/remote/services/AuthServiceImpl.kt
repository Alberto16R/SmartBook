package com.cecar.smartbook.data.remote.services

import com.cecar.smartbook.data.remote.api.ApiRoutes
import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.data.remote.request.auth.ForgotPasswordRequest
import com.cecar.smartbook.data.remote.request.auth.LoginRequest
import com.cecar.smartbook.data.remote.request.auth.ResetPasswordRequest
import com.cecar.smartbook.data.remote.response.AuthResponse
import com.cecar.smartbook.utils.Constants
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AuthServiceImpl : AuthService {

    private val client =
        HttpClientProvider.client

    override suspend fun login(
        request: LoginRequest
    ): AuthResponse {

        return client.post(

            "${Constants.BASE_URL}${ApiRoutes.LOGIN}"

        ) {

            contentType(ContentType.Application.Json)

            setBody(request)

        }.body()
    }

    override suspend fun forgotPassword(
        request: ForgotPasswordRequest
    ) {
    }

    override suspend fun resetPassword(
        request: ResetPasswordRequest
    ) {
    }
}