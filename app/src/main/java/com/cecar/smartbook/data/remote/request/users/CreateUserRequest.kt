package com.cecar.smartbook.data.remote.request.users

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserRequest(

    val identificacion: String,

    val nombres: String,

    val email: String,

    val password: String,

    val rol: Int
)