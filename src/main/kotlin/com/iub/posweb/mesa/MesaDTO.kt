package com.iub.posweb.mesa

data class MesaRequest(
    val numero: String,
    val capacidad: Int = 4,
    val estado: String = "DISPONIBLE"
)

data class MesaResponse(
    val id: Long?,
    val numero: String,
    val capacidad: Int,
    val estado: String
)

data class MesaEstadoRequest(
    val estado: String
)
