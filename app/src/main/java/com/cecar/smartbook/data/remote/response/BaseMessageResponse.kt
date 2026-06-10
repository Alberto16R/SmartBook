package com.cecar.smartbook.data.remote.response

import kotlinx.serialization.Serializable

@Serializable
data class BaseMessageResponse(
    val mensaje: String
)