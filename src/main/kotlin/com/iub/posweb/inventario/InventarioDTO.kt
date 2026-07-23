package com.iub.posweb.inventario

import java.math.BigDecimal

data class InventarioRequest(
    val productoId: Long,
    val cantidad: BigDecimal = BigDecimal.ZERO,
    val cantidadMinima: BigDecimal = BigDecimal.TEN
)

data class InventarioResponse(
    val id: Long?,
    val productoId: Long?,
    val productoNombre: String?,
    val cantidad: BigDecimal,
    val cantidadMinima: BigDecimal
)

data class MovimientoInventarioRequest(
    val inventarioId: Long,
    val tipo: String,
    val cantidad: BigDecimal,
    val motivo: String? = null,
    val usuarioId: Long? = null
)
