package com.iub.posweb.dto

import com.iub.posweb.model.RolUsuario
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class UsuarioRequest(
    @field:NotBlank(message = "Nombre es obligatorio")
    @field:Size(min = 2, max = 100)
    val nombre: String,

    @field:Email(message = "Email inválido")
    @field:NotBlank(message = "Email es obligatorio")
    val email: String,

    @field:NotBlank(message = "Contraseña es obligatoria")
    @field:Size(min = 6, message = "Contraseña debe tener al menos 6 caracteres")
    val password: String,

    @field:NotNull(message = "Rol es obligatorio")
    val rol: RolUsuario = RolUsuario.MESERO
)

data class UsuarioResponse(
    val id: Long?,
    val nombre: String,
    val email: String,
    val rol: String,
    val activo: Boolean
)

data class UsuarioLoginRequest(
    val email: String,
    val password: String
)
