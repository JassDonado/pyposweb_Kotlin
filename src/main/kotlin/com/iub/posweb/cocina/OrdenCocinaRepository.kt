package com.iub.posweb.cocina

import org.springframework.data.jpa.repository.JpaRepository

interface OrdenCocinaRepository : JpaRepository<OrdenCocina, Long> {
    fun findByEstado(estado: String): List<OrdenCocina>
    fun findByPedidoId(pedidoId: Long): OrdenCocina?
}
