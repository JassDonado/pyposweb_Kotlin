package com.iub.posweb.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ClienteRequest(
    @field:NotBlank(message = "Nombre es obligatorio")
    @field:Size(min = 2, max = 150)
    val nombre: String,

    val telefono: String? = null,

    val email: String? = null,

    val direccion: String? = null
)

data class ClienteResponse(
    val id: Long?,
    val nombre: String,
    val telefono: String?,
    val email: String?,
    val direccion: String?
)
