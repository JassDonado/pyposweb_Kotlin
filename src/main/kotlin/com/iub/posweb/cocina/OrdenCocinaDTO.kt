package com.iub.posweb.cocina

import com.iub.posweb.pedido.PedidoResponse

data class OrdenCocinaEstadoRequest(
    val estado: String
)

data class OrdenCocinaResponse(
    val id: Long?,
    val pedido: PedidoResponse?,
    val estado: String
)
