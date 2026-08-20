package com.iub.posweb.dto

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

data class ClienteFrecuenteResponse(
    val clienteId: Long?,
    val nombre: String?,
    val email: String?,
    val cantidadPedidos: Long,
    val totalComprado: BigDecimal
)

data class IngresoMensualResponse(
    val anio: Int,
    val mes: Int,
    val total: BigDecimal,
    val cantidadPedidos: Long
)
