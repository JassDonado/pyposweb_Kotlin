package com.iub.posweb.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import java.math.BigDecimal

data class ProductoRequest(
    @field:NotBlank(message = "Nombre es obligatorio")
    @field:Size(min = 2, max = 150, message = "Nombre debe tener entre 2 y 150 caracteres")
    val nombre: String,

    val descripcion: String? = null,

    @field:Positive(message = "Precio debe ser mayor a cero")
    val precio: BigDecimal,

    @field:PositiveOrZero(message = "Stock no puede ser negativo")
    val stock: Int = 0,

    val categoriaId: Long? = null
)

data class ProductoResponse(
    val id: Long?,
    val nombre: String,
    val descripcion: String?,
    val precio: BigDecimal,
    val stock: Int,
    val categoriaId: Long?,
    val categoriaNombre: String?,
    val activo: Boolean
)
