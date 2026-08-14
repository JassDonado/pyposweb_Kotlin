package com.iub.posweb.dto

import com.iub.posweb.model.PedidoEstado
import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal

data class DetallePedidoRequest(
    @field:NotNull(message = "Producto ID es obligatorio")
    val productoId: Long,

    @field:Positive(message = "Cantidad debe ser mayor a cero")
    val cantidad: Int = 1
)

data class PedidoRequest(
    val mesaId: Long? = null,

    @field:NotNull(message = "Usuario ID es obligatorio")
    val usuarioId: Long,

    val clienteId: Long? = null,

    val clienteNombre: String? = null,

    val nota: String? = null,

    @field:NotEmpty(message = "Debe incluir al menos un item")
    @field:Valid
    val items: List<DetallePedidoRequest>
)

data class PedidoEstadoRequest(
    @field:NotNull(message = "Estado es obligatorio")
    val estado: PedidoEstado
)

data class DetallePedidoResponse(
    val id: Long?,
    val producto: ProductoResponse?,
    val cantidad: Int,
    val precioUnitario: BigDecimal,
    val subtotal: BigDecimal
)

data class PedidoResponse(
    val id: Long?,
    val mesaId: Long?,
    val mesaNumero: String?,
    val usuarioId: Long?,
    val usuarioNombre: String?,
    val clienteId: Long?,
    val clienteNombre: String?,
    val estado: String,
    val total: BigDecimal,
    val nota: String?,
    val facturaId: Long? = null,
    val detalles: List<DetallePedidoResponse>
)
