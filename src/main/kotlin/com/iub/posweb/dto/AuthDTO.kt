package com.iub.posweb.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class LoginRequest(
    @field:Email(message = "Email inválido")
    @field:NotBlank(message = "Email es obligatorio")
    val email: String,

    @field:NotBlank(message = "Contraseña es obligatoria")
    val password: String
)

data class RegisterRequest(
    @field:NotBlank(message = "Nombre es obligatorio")
    @field:Size(min = 2, max = 100, message = "Nombre debe tener entre 2 y 100 caracteres")
    val nombre: String,

    @field:Email(message = "Email inválido")
    @field:NotBlank(message = "Email es obligatorio")
    val email: String,

    @field:NotBlank(message = "Contraseña es obligatoria")
    @field:Size(min = 6, message = "Contraseña debe tener al menos 6 caracteres")
    val password: String
)

data class LoginResponse(
    val token: String,
    val tipo: String = "Bearer",
    val usuarioId: Long?,
    val nombre: String,
    val email: String,
    val rol: String
)
