package com.iub.posweb.usuario

data class UsuarioRequest(
    val nombre: String,
    val email: String,
    val password: String,
    val rol: String = "CAJERO"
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
