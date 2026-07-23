package com.iub.posweb.reporte

import java.math.BigDecimal

data class VentaDiariaResponse(
    val fecha: String,
    val total: BigDecimal,
    val cantidadPedidos: Long
)

data class VentaPorMetodoPagoResponse(
    val metodoPago: String,
    val total: BigDecimal
)

data class ProductoMasVendidoResponse(
    val productoId: Long?,
    val productoNombre: String?,
    val cantidadVendida: Long,
    val totalIngresos: BigDecimal
)
