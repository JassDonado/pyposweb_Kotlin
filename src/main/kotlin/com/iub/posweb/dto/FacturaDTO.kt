package com.iub.posweb.dto

import com.iub.posweb.model.MetodoPago
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class FacturaRequest(
    @field:NotNull(message = "Pedido ID es obligatorio")
    val pedidoId: Long,

    @field:NotNull(message = "Método de pago es obligatorio")
    val metodoPago: MetodoPago = MetodoPago.EFECTIVO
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
