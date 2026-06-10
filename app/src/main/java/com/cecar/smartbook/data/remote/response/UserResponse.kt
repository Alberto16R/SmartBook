package com.cecar.smartbook.data.remote.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(

    @SerialName("id")
    val id: Int,

    @SerialName("identificacion")
    val identification: String,

    @SerialName("nombres")
    val names: String,

    @SerialName("email")
    val email: String,

    @SerialName("rol")
    val role: String,

    @SerialName("activo")
    val active: Boolean
)