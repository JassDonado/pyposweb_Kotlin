package com.iub.posweb.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CategoriaRequest(
    @field:NotBlank(message = "Nombre es obligatorio")
    @field:Size(min = 2, max = 100, message = "Nombre debe tener entre 2 y 100 caracteres")
    val nombre: String,

    val descripcion: String? = null
)

data class CategoriaResponse(
    val id: Long?,
    val nombre: String,
    val descripcion: String?
)
