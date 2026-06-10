package com.cecar.smartbook.data.remote.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(

    @SerialName("mensaje")
    val message: String? = null
)