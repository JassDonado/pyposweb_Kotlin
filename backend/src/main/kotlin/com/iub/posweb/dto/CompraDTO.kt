package com.iub.posweb.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class DetalleCompraRequest(
    @field:NotNull(message = "Producto es obligatorio")
    val productoId: Long,

    @field:NotNull(message = "Cantidad es obligatoria")
    @field:Min(value = 1, message = "La cantidad debe ser al menos 1")
    val cantidad: Int,

    @field:NotNull(message = "Precio unitario es obligatorio")
    @field:Min(value = 0, message = "El precio no puede ser negativo")
    val precioUnitario: BigDecimal
)

data class CompraRequest(
    @field:NotNull(message = "Proveedor es obligatorio")
    val proveedorId: Long,

    val notas: String? = null,

    @field:NotNull(message = "Detalles son obligatorios")
    val detalles: List<DetalleCompraRequest>
)

data class DetalleCompraResponse(
    val id: Long?,
    val productoId: Long?,
    val productoNombre: String?,
    val cantidad: Int,
    val precioUnitario: BigDecimal,
    val subtotal: BigDecimal
)

data class CompraResponse(
    val id: Long?,
    val proveedorId: Long?,
    val proveedorNombre: String?,
    val total: BigDecimal,
    val estado: String,
    val notas: String?,
    val detalles: List<DetalleCompraResponse>,
    val createdAt: String?,
    val updatedAt: String?
)

data class CompraEstadoRequest(
    @field:NotNull(message = "Estado es obligatorio")
    val estado: String
)
