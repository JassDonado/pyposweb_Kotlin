package com.iub.posweb.dto

import com.iub.posweb.model.OrdenCocinaEstado
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

data class OrdenCocinaEstadoRequest(
    @field:NotNull(message = "Estado es obligatorio")
    val estado: OrdenCocinaEstado
)

data class OrdenCocinaResponse(
    val id: Long?,
    val pedido: PedidoResponse?,
    val estado: String,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null
)
