package com.iub.posweb.factura

import java.math.BigDecimal

data class FacturaRequest(
    val pedidoId: Long,
    val metodoPago: String = "EFECTIVO"
)

data class FacturaDetalleResponse(
    val productoId: Long?,
    val productoNombre: String?,
    val cantidad: Int,
    val precioUnitario: BigDecimal,
    val subtotal: BigDecimal
)

data class FacturaResponse(
    val id: Long?,
    val pedidoId: Long?,
    val mesaNumero: String?,
    val clienteNombre: String?,
    val subtotal: BigDecimal,
    val impuesto: BigDecimal,
    val total: BigDecimal,
    val metodoPago: String,
    val detalles: List<FacturaDetalleResponse>
)
