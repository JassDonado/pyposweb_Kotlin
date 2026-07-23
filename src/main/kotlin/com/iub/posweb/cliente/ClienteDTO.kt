package com.iub.posweb.cliente

data class ClienteRequest(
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
