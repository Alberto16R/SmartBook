package com.cecar.smartbook.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Client(
    val id: Int? = null,
    val identificacion: String,
    val nombres: String,
    val email: String,
    val celular: String,
    val fechaNacimiento: String
)
