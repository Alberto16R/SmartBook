package com.cecar.smartbook.data.remote.request.auth

import kotlinx.serialization.Serializable

@Serializable
data class ResetPasswordRequest(

    val email: String,

    val code: String,

    val newPassword: String,

    val confirmPassword: String
)