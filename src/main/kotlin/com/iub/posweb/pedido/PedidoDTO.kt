package com.iub.posweb.pedido

import com.iub.posweb.producto.ProductoResponse
import java.math.BigDecimal

data class DetallePedidoRequest(
    val productoId: Long,
    val cantidad: Int = 1
)

data class PedidoRequest(
    val mesaId: Long? = null,
    val usuarioId: Long,
    val clienteId: Long? = null,
    val nota: String? = null,
    val items: List<DetallePedidoRequest>
)

data class PedidoEstadoRequest(
    val estado: String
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
    val detalles: List<DetallePedidoResponse>
)
