package com.cecar.smartbook.data.remote.dto.users

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(

    val id: Int,

    val identificacion: String,

    val nombres: String,

    val email: String,

    val rol: String,

    val activo: Boolean
)