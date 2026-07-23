package com.iub.posweb.auth

data class LoginRequest(
    val email: String,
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
