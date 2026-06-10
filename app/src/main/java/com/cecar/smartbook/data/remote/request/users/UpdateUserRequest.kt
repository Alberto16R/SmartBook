package com.cecar.smartbook.data.remote.request.users

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserRequest(

    val nombres: String,

    val email: String,

    val rol: Int,

    val activo: Boolean
)