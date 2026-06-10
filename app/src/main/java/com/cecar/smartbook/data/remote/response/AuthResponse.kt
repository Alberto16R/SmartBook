package com.cecar.smartbook.data.remote.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(

    @SerialName("token")
    val token: String? = null,

    @SerialName("usuario")
    val user: UserResponse? = null
)