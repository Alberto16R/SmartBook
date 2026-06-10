package com.cecar.smartbook.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Lot(
    @SerialName("codigo")
    val lote: Int,
    val actual: Boolean = false
)
