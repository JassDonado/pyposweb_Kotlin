package com.iub.posweb.proveedor

data class ProveedorRequest(
    val nombre: String,
    val contacto: String? = null,
    val telefono: String? = null,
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
