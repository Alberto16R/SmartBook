package com.cecar.smartbook.domain.repository

import com.cecar.smartbook.data.remote.request.auth.ForgotPasswordRequest
import com.cecar.smartbook.data.remote.request.auth.LoginRequest
import com.cecar.smartbook.data.remote.request.auth.ResetPasswordRequest
import com.cecar.smartbook.data.remote.response.AuthResponse

interface AuthRepository {

    suspend fun login(
        request: LoginRequest
    ): AuthResponse

    suspend fun forgotPassword(
        request: ForgotPasswordRequest
    )

    suspend fun resetPassword(
        request: ResetPasswordRequest
    )
}