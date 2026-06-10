package com.cecar.smartbook.data.remote.dto.users

import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(

    val id: Int,

    val nombres: String,

    val email: String,

    val rol: String
)