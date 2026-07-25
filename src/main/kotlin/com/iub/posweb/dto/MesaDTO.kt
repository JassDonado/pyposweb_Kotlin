package com.iub.posweb.dto

import com.iub.posweb.model.MesaEstado
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

data class MesaRequest(
    @field:NotBlank(message = "Número de mesa es obligatorio")
    @field:Size(max = 10)
    val numero: String,

    @field:Positive(message = "Capacidad debe ser mayor a cero")
    val capacidad: Int = 4,

    @field:NotNull(message = "Estado es obligatorio")
    val estado: MesaEstado = MesaEstado.DISPONIBLE
)

data class MesaResponse(
    val id: Long?,
    val numero: String,
    val capacidad: Int,
    val estado: String
)

data class MesaEstadoRequest(
    @field:NotNull(message = "Estado es obligatorio")
    val estado: MesaEstado
)
