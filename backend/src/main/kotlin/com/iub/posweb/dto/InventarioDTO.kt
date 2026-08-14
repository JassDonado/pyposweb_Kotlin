package com.iub.posweb.dto

import com.iub.posweb.model.TipoMovimiento
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.PositiveOrZero
import java.math.BigDecimal

data class InventarioRequest(
    @field:NotNull(message = "Producto ID es obligatorio")
    val productoId: Long,

    @field:NotNull(message = "Cantidad es obligatoria")
    @field:PositiveOrZero(message = "La cantidad no puede ser negativa")
    val cantidad: BigDecimal = BigDecimal.ZERO,

    @field:NotNull(message = "Cantidad mínima es obligatoria")
    @field:PositiveOrZero(message = "La cantidad mínima no puede ser negativa")
    val cantidadMinima: BigDecimal = BigDecimal.TEN,

    val proveedorId: Long? = null
)

data class InventarioResponse(
    val id: Long?,
    val productoId: Long?,
    val productoNombre: String?,
    val cantidad: BigDecimal,
    val cantidadMinima: BigDecimal,
    val proveedorId: Long?,
    val proveedorNombre: String?
)

data class MovimientoInventarioRequest(
    @field:NotNull(message = "Inventario ID es obligatorio")
    val inventarioId: Long,

    @field:NotNull(message = "Tipo de movimiento es obligatorio")
    val tipo: TipoMovimiento,

    @field:Positive(message = "Cantidad debe ser mayor a cero")
    val cantidad: BigDecimal,

    val motivo: String? = null,

    val usuarioId: Long? = null
)
