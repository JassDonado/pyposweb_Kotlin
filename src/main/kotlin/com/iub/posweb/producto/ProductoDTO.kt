package com.iub.posweb.producto

import java.math.BigDecimal

data class ProductoRequest(
    val nombre: String,
    val descripcion: String? = null,
    val precio: BigDecimal,
    val categoriaId: Long? = null
)

data class ProductoResponse(
    val id: Long?,
    val nombre: String,
    val descripcion: String?,
    val precio: BigDecimal,
    val categoriaId: Long?,
    val categoriaNombre: String?,
    val activo: Boolean
)
