package com.iub.posweb.menu

data class CategoriaRequest(
    val nombre: String,
    val descripcion: String? = null
)

data class CategoriaResponse(
    val id: Long?,
    val nombre: String,
    val descripcion: String?
)
