package com.cecar.smartbook.domain.model

data class User(

    val id: Int,

    val identificacion: String,

    val nombres: String,

    val email: String,

    val rol: String,

    val activo: Boolean
)