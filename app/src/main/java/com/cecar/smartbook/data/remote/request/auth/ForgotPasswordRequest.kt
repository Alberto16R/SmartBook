package com.cecar.smartbook.data.remote.request.auth

import kotlinx.serialization.Serializable

@Serializable
data class ForgotPasswordRequest(

    val email: String
)