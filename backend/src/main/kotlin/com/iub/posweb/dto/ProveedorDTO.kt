package com.iub.posweb.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ProveedorRequest(
    @field:NotBlank(message = "Nombre es obligatorio")
    @field:Size(min = 2, max = 150)
    val nombre: String,

    val contacto: String? = null,

    @field:Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
    val telefono: String? = null,

    @field:Email(message = "Email inválido")
    val email: String? = null,

    val direccion: String? = null
)

data class ProveedorResponse(
    val id: Long?,
    val nombre: String,
    val contacto: String?,
    val telefono: String?,
    val email: String?,
    val direccion: String?
)
