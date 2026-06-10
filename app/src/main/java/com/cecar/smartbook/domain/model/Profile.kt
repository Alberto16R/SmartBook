package com.cecar.smartbook.domain.model

data class Profile(

    val id: Int,

    val nombres: String,

    val email: String,

    val rol: String
) {

    val isAdmin: Boolean
        get() = rol == "Admin"
}