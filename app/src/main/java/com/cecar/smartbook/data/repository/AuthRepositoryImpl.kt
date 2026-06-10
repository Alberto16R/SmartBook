package com.cecar.smartbook.data.repository

import com.cecar.smartbook.data.remote.request.auth.ForgotPasswordRequest
import com.cecar.smartbook.data.remote.request.auth.LoginRequest
import com.cecar.smartbook.data.remote.request.auth.ResetPasswordRequest
import com.cecar.smartbook.data.remote.response.AuthResponse
import com.cecar.smartbook.data.remote.services.AuthService
import com.cecar.smartbook.data.remote.services.AuthServiceImpl
import com.cecar.smartbook.domain.repository.AuthRepository

class AuthRepositoryImpl : AuthRepository {

    private val authService: AuthService =
        AuthServiceImpl()

    override suspend fun login(
        request: LoginRequest
    ): AuthResponse {

        return authService.login(request)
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